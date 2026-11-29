// Web stub for UnityAdsManager.kt.
// TODO: Replace with a web ad SDK (e.g., Google AdSense / H5 Games Ads) if deploying monetized web ads.

const INTERSTITIAL_FREQUENCY = 3;
const INTERSTITIAL_COOLDOWN_MS = 25_000;

class WebAdManager {
  private gameOverCount = 0;
  private lastInterstitialShownAtMs = 0;

  isRewardedReady(): boolean {
    return true;
  }

  recordGameOver(): void {
    this.gameOverCount += 1;
  }

  showInterstitialIfDue(onFinished: () => void): void {
    const now = Date.now();
    const dueByCount =
      this.gameOverCount > 0 && this.gameOverCount % INTERSTITIAL_FREQUENCY === 0;
    const cooldownCleared = now - this.lastInterstitialShownAtMs >= INTERSTITIAL_COOLDOWN_MS;

    if (dueByCount && cooldownCleared) {
      this.lastInterstitialShownAtMs = now;
    }
    // No blocking native interstitial SDK on web; proceed immediately.
    onFinished();
  }
}

export const AdManager = new WebAdManager();
