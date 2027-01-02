# Exact, one-off iOS hotfix exception. The trusted main workflow owns the SHA pin;
# the release checkout independently verifies its origin and the immutable pin.
module Bandalart
  module ReleaseSource
    HOTFIX_BRANCH = "release/ios-1.12.1-att-glass-dot".freeze
    HOTFIX_VERSION = "1.12.1".freeze
    HOTFIX_WORKFLOW = "Nexters/BandalArt-KMP/.github/workflows/release-cd.yml@refs/heads/main".freeze
    HOTFIX_ACTOR = "easyhooon".freeze

    def self.verify!(env:, platform:, actual_sha:, remote_main_sha:, remote_hotfix_sha: nil, marketing_version: nil)
      raise ArgumentError, "Mutating release lanes run only in GitHub Actions" unless env["CI"] == "true"
      raise ArgumentError, "Release CD only runs from main" unless env["GITHUB_REF"] == "refs/heads/main"
      expected_sha = env["GITHUB_SHA"]
      unless env["IOS_RELEASE_SOURCE"] == "ios-1.12.1-hotfix"
        raise ArgumentError, "Unknown release source" unless [nil, "", "main"].include?(env["IOS_RELEASE_SOURCE"])
        raise ArgumentError, "Checked out SHA does not match GITHUB_SHA" unless actual_sha == expected_sha
        raise ArgumentError, "main advanced after this release was queued; dispatch the latest main instead" unless actual_sha == remote_main_sha
        return
      end

      raise ArgumentError, "Hotfix lane is iOS only" unless platform == :ios && env["IOS_HOTFIX_TARGET"] == "ios"
      raise ArgumentError, "Hotfix requires explicit confirmation" unless env["IOS_HOTFIX_CONFIRMED"] == "true"
      raise ArgumentError, "Hotfix requires trusted main workflow dispatch" unless env["GITHUB_EVENT_NAME"] == "workflow_dispatch" && env["GITHUB_WORKFLOW_REF"] == HOTFIX_WORKFLOW
      raise ArgumentError, "Hotfix requires approved actor" unless env["GITHUB_ACTOR"] == HOTFIX_ACTOR && env["IOS_HOTFIX_TRIGGERING_ACTOR"] == HOTFIX_ACTOR
      raise ArgumentError, "Hotfix main orchestrator advanced" unless expected_sha && expected_sha == remote_main_sha
      raise ArgumentError, "Unexpected hotfix ref" unless env["IOS_HOTFIX_BRANCH"] == HOTFIX_BRANCH
      sha = env["IOS_HOTFIX_SHA"]
      raise ArgumentError, "Invalid hotfix SHA pin" unless sha && sha.match?(/\A[0-9a-f]{40}\z/)
      raise ArgumentError, "Hotfix checkout or remote tip does not match pinned SHA" unless actual_sha == sha && remote_hotfix_sha == sha
      raise ArgumentError, "Unexpected hotfix marketing version" unless marketing_version == HOTFIX_VERSION
      raise ArgumentError, "Hotfix production ads mode required" unless env["IOS_ADS_MODE"] == "production"
    end
  end
end
