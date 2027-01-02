require "open3"
require "tempfile"
require "yaml"

class IosHotfixWorkflowTest
  FILE = File.expand_path("../../.github/workflows/release-cd.yml", __dir__)
  GUARD = YAML.load_file(FILE).fetch("jobs").fetch("guard").fetch("steps").first.fetch("run")
  SHA = "7b7991d2ea826a1037d3e3881d6cad074765cb64".freeze
  MAIN = "a" * 40
  DEFAULT = {
    "RELEASE_REF" => "refs/heads/main", "RELEASE_CONFIRMED" => "true", "ANDROID_UPDATE_PRIORITY" => "0",
    "IOS_ADS_MODE" => "production", "RELEASE_SOURCE" => "main", "RELEASE_TARGET" => "both", "GITHUB_SHA" => MAIN,
    "GITHUB_ACTOR" => "easyhooon", "RELEASE_TRIGGERING_ACTOR" => "easyhooon", "GITHUB_EVENT_NAME" => "workflow_dispatch",
    "GITHUB_WORKFLOW_REF" => "Nexters/BandalArt-KMP/.github/workflows/release-cd.yml@refs/heads/main",
  }.freeze
  HOTFIX = DEFAULT.merge("RELEASE_SOURCE" => "ios-1.12.1-hotfix", "RELEASE_TARGET" => "ios").freeze

  def assert_equal(expected, actual, message = nil)
    raise "Expected #{expected}, got #{actual}: #{message}" unless expected == actual
    @assertions = (@assertions || 0) + 1
  end

  def run
    methods.grep(/^test_/).sort.each { |test| public_send(test) }
    puts "Release workflow: #{@assertions} checks passed"
  end

  def guard(env)
    Tempfile.create("release-guard-output") do |output|
      _, _, status = Open3.capture3(env.merge("GITHUB_OUTPUT" => output.path), "bash", "-c", GUARD)
      [status.success?, File.read(output.path).strip]
    end
  end

  def test_main_source_remains_default
    assert_equal [true, "checkout_sha=#{MAIN}"], guard(DEFAULT)
    assert_equal [true, "checkout_sha=#{MAIN}"], guard(DEFAULT.merge("RELEASE_TARGET" => "android", "GITHUB_ACTOR" => "other"))
    assert_equal [true, "checkout_sha=#{MAIN}"], guard(DEFAULT.merge("RELEASE_TARGET" => "ios", "IOS_ADS_MODE" => "test"))
  end

  def test_hotfix_source_is_pinned
    assert_equal [true, "checkout_sha=#{SHA}"], guard(HOTFIX)
    # An injected arbitrary SHA is ignored rather than treated as user input.
    assert_equal [true, "checkout_sha=#{SHA}"], guard(HOTFIX.merge("IOS_HOTFIX_SHA" => MAIN))
  end

  def test_invalid_hotfix_requests_rejected
    {
      "RELEASE_REF" => "refs/heads/other", "RELEASE_CONFIRMED" => "false", "RELEASE_TARGET" => "both",
      "IOS_ADS_MODE" => "test", "GITHUB_ACTOR" => "other", "RELEASE_TRIGGERING_ACTOR" => "other",
      "GITHUB_EVENT_NAME" => "pull_request", "GITHUB_WORKFLOW_REF" => "other", "RELEASE_SOURCE" => "arbitrary",
    }.each do |key, value|
      assert_equal [false, ""], guard(HOTFIX.merge(key => value)), key
    end
  end
end

IosHotfixWorkflowTest.new.run
