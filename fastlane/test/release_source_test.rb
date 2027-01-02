require_relative "../lib/release_source"

class ReleaseSourceTest
  SOURCE = Bandalart::ReleaseSource
  MAIN = "a" * 40
  HOTFIX = "b" * 40
  BASE = { "CI" => "true", "GITHUB_REF" => "refs/heads/main", "GITHUB_SHA" => MAIN }.freeze
  SPECIAL = BASE.merge(
    "IOS_RELEASE_SOURCE" => "ios-1.12.1-hotfix", "IOS_HOTFIX_TARGET" => "ios", "IOS_HOTFIX_CONFIRMED" => "true",
    "GITHUB_EVENT_NAME" => "workflow_dispatch", "GITHUB_WORKFLOW_REF" => SOURCE::HOTFIX_WORKFLOW,
    "GITHUB_ACTOR" => "easyhooon", "IOS_HOTFIX_TRIGGERING_ACTOR" => "easyhooon",
    "IOS_HOTFIX_BRANCH" => SOURCE::HOTFIX_BRANCH, "IOS_HOTFIX_SHA" => HOTFIX, "IOS_ADS_MODE" => "production",
  ).freeze

  def assert_raises(error_class, message = nil)
    yield
    raise "Expected #{error_class}: #{message}"
  rescue error_class
    @assertions = (@assertions || 0) + 1
  end

  def run
    methods.grep(/^test_/).sort.each { |test| public_send(test) }
    puts "Release source: all checks passed (#{@assertions} explicit rejection cases)"
  end

  def assert_hotfix(env: SPECIAL, platform: :ios, actual: HOTFIX, remote_hotfix: HOTFIX, remote_main: MAIN, version: "1.12.1")
    SOURCE.verify!(env: env, platform: platform, actual_sha: actual, remote_main_sha: remote_main,
                   remote_hotfix_sha: remote_hotfix, marketing_version: version)
  end

  def test_main_unchanged
    SOURCE.verify!(env: BASE, platform: :ios, actual_sha: MAIN, remote_main_sha: MAIN)
    SOURCE.verify!(env: BASE.merge("IOS_RELEASE_SOURCE" => "main"), platform: nil, actual_sha: MAIN, remote_main_sha: MAIN)
    assert_raises(ArgumentError) { SOURCE.verify!(env: BASE, platform: nil, actual_sha: HOTFIX, remote_main_sha: MAIN) }
    assert_raises(ArgumentError) { SOURCE.verify!(env: BASE, platform: nil, actual_sha: MAIN, remote_main_sha: HOTFIX) }
  end

  def test_exact_hotfix
    assert_hotfix
  end

  def test_wrong_input_rejected
    {
      "CI" => "false", "GITHUB_REF" => "refs/heads/other", "GITHUB_EVENT_NAME" => "pull_request",
      "GITHUB_WORKFLOW_REF" => "other/workflow.yml@refs/heads/main", "GITHUB_ACTOR" => "other",
      "IOS_HOTFIX_TRIGGERING_ACTOR" => "other", "IOS_HOTFIX_TARGET" => "both", "IOS_HOTFIX_CONFIRMED" => "false",
      "IOS_HOTFIX_BRANCH" => "release/other", "IOS_HOTFIX_SHA" => "abc", "IOS_ADS_MODE" => "test",
      "IOS_RELEASE_SOURCE" => "generic", "GITHUB_SHA" => HOTFIX,
    }.each do |key, value|
      assert_raises(ArgumentError, key) { assert_hotfix(env: SPECIAL.merge(key => value)) }
    end
  end

  def test_wrong_platform_sha_tip_version_rejected
    assert_raises(ArgumentError) { assert_hotfix(platform: nil) }
    assert_raises(ArgumentError) { assert_hotfix(actual: MAIN) }
    assert_raises(ArgumentError) { assert_hotfix(remote_hotfix: MAIN) }
    assert_raises(ArgumentError) { assert_hotfix(remote_main: HOTFIX) }
    assert_raises(ArgumentError) { assert_hotfix(version: "1.12.2") }
  end
end

ReleaseSourceTest.new.run
