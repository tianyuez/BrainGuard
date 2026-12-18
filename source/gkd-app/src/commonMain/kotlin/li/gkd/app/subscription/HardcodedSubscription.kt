package li.gkd.app.subscription

import io.ktor.client.request.get
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import li.gkd.app.logging.LogUtils
import li.gkd.app.network.NetworkClients
import li.gkd.db.Db
import li.gkd.db.SubscriptionIds

/**
 * Stable branch URL: it always points at the latest rules commit, and GKD refreshes it
 * automatically. jsDelivr may cache a branch for up to ~12h; [purgeHardcodedCdn] asks jsDelivr to
 * refresh it before each scheduled check.
 */
const val HARDCODED_SUBSCRIPTION_URL =
    "https://cdn.jsdelivr.net/gh/tianyuez/gkd-rules@main/rules2.json5"

private const val HARDCODED_REPO_CDN_PREFIX =
    "https://cdn.jsdelivr.net/gh/tianyuez/gkd-rules@"

private const val SEED_ATTEMPTS = 3
private const val SEED_RETRY_DELAY_MILLIS = 20_000L

/**
 * Best-effort jsDelivr cache purge for the hardcoded subscription. A branch URL can be cached for
 * up to ~12h; purging before the scheduled check makes new rule commits visible promptly without
 * any user action. Failure/timeout is ignored.
 */
internal suspend fun purgeHardcodedCdn() {
    if (SubscriptionRepository.existingUpdateUrls().none { it == HARDCODED_SUBSCRIPTION_URL }) return
    val purgeUrl =
        HARDCODED_SUBSCRIPTION_URL.replace(
            "https://cdn.jsdelivr.net/",
            "https://purge.jsdelivr.net/",
        )
    withTimeoutOrNull(5_000L) {
        runCatching { NetworkClients.client.get(purgeUrl) }
    }
}

/**
 * Rewrites a previously pinned commit URL (from older builds) to the stable branch URL, so an
 * installed app keeps receiving updates without ending up with two copies of the same rules.
 */
private suspend fun migratePinnedUrls() {
    val items = Db.subsItemDao.queryAll()
    val stale =
        items.filter { item ->
            val url = item.updateUrl ?: return@filter false
            url != HARDCODED_SUBSCRIPTION_URL && url.startsWith(HARDCODED_REPO_CDN_PREFIX)
        }
    if (stale.isEmpty()) return
    val hasStable = items.any { it.updateUrl == HARDCODED_SUBSCRIPTION_URL }
    if (hasStable) {
        // The stable item already holds the same ruleset; drop the stale duplicates.
        stale.forEach { item ->
            SubscriptionRepository.delete(item.id)
            LogUtils.i("hardcoded subscription: removed stale pinned item ${item.updateUrl}")
        }
        return
    }
    val first = stale.first()
    val result = SubscriptionRepository.addOrModifyRemote(HARDCODED_SUBSCRIPTION_URL, id = first.id)
    LogUtils.i("hardcoded subscription: migrated ${first.updateUrl} -> $result")
    stale.drop(1).forEach { item ->
        SubscriptionRepository.delete(item.id)
        LogUtils.i("hardcoded subscription: removed extra pinned item ${item.updateUrl}")
    }
}

/**
 * Removes a leftover local import of the same ruleset so each rule is executed only once.
 * The local item is deleted only when its raw subscription id matches the freshly seeded remote.
 */
private suspend fun removeDuplicateLocalSubscription() {
    val snapshot = SubscriptionRepository.snapshotFlow.value.value ?: return
    val items = Db.subsItemDao.queryAll()
    val remoteItem = items.firstOrNull { it.updateUrl == HARDCODED_SUBSCRIPTION_URL } ?: return
    val localItem = items.firstOrNull { it.id == SubscriptionIds.LOCAL } ?: return
    val remoteId = snapshot.subscriptions[remoteItem.id]?.id ?: return
    val localId = snapshot.subscriptions[localItem.id]?.id ?: return
    if (remoteId != localId) return
    SubscriptionRepository.delete(localItem.id)
    LogUtils.i("hardcoded subscription: removed duplicate local subscription")
}

/**
 * Ensures the hardcoded rules are present and enabled. Safe to call on every launch: when the URL
 * is already registered this only re-enables the item.
 */
suspend fun seedHardcodedSubscription() {
    SubscriptionRepository.enableAllSubscriptions()
    migratePinnedUrls()
    if (HARDCODED_SUBSCRIPTION_URL in SubscriptionRepository.existingUpdateUrls()) {
        SubscriptionRepository.enableByUpdateUrl(HARDCODED_SUBSCRIPTION_URL)
        return
    }
    repeat(SEED_ATTEMPTS) { attempt ->
        val result =
            runCatching { SubscriptionRepository.addOrModifyRemote(HARDCODED_SUBSCRIPTION_URL) }
                .onFailure { LogUtils.w("hardcoded subscription: add threw", it) }
                .getOrNull()
        when {
            result == null -> Unit

            result is SubscriptionResult.Success -> {
                SubscriptionRepository.enableByUpdateUrl(HARDCODED_SUBSCRIPTION_URL)
                removeDuplicateLocalSubscription()
                LogUtils.i("hardcoded subscription: seeded, kind=${result.kind}")
                return
            }

            result is SubscriptionResult.Failure &&
                (result.reason == SubscriptionResult.FailureReason.AlreadyExists ||
                    result.reason == SubscriptionResult.FailureReason.DuplicateUrl) -> {
                SubscriptionRepository.enableByUpdateUrl(HARDCODED_SUBSCRIPTION_URL)
                LogUtils.i("hardcoded subscription: already present (${result.reason})")
                return
            }

            else -> LogUtils.w("hardcoded subscription: attempt ${attempt + 1} failed: $result")
        }
        if (attempt < SEED_ATTEMPTS - 1) delay(SEED_RETRY_DELAY_MILLIS)
    }
}
