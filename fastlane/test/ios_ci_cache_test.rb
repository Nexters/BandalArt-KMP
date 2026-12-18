repo_root = File.expand_path("../..", __dir__)
ci_workflow = File.read(File.join(repo_root, ".github/workflows/android-ci.yml"))
seed_workflow = File.read(File.join(repo_root, ".github/workflows/ios-cache-seed.yml"))
release_workflow = File.read(File.join(repo_root, ".github/workflows/release-cd.yml"))
fastfile = File.read(File.join(repo_root, "fastlane/Fastfile"))
gradle_properties = File.read(File.join(repo_root, "gradle.properties"))
kmp_cache_script = File.read(File.join(repo_root, "fastlane/scripts/prepare_cached_kmp_frameworks.rb"))

[ci_workflow, release_workflow].each do |workflow|
  unless workflow.include?("IOS_DERIVED_DATA_PATH") &&
         workflow.include?("actions/cache/restore@") &&
         workflow.include?("actions/cache/save@") &&
         workflow.include?("~/.konan") &&
         workflow.include?("/SourcePackages") &&
         workflow.include?("/Build")
    raise "iOS workflows must restore and save Kotlin/Native, SwiftPM, and Xcode build caches"
  end
end

unless ci_workflow.include?("Detect iOS build inputs") &&
       ci_workflow.include?(".github/workflows/ios-cache-seed.yml") &&
       ci_workflow.include?("needs.changes.outputs.ios == 'true'") &&
       ci_workflow.match?(/success\|skipped/)
  raise "PR CI must skip the iOS build only when iOS inputs are unchanged"
end

unless ci_workflow.include?("-showBuildTimingSummary") &&
       ci_workflow.include?("Report iOS build performance") &&
       release_workflow.include?("Report iOS release performance")
  raise "iOS CI and CD must report cache status and build timing"
end

unless fastfile.include?("clean: false") &&
       fastfile.include?("derived_data_path: derived_data_path") &&
       fastfile.include?("-showBuildTimingSummary") &&
       fastfile.include?('Archive: `#{archive_duration_seconds}s`') &&
       fastfile.include?('Upload and processing: `#{upload_duration_seconds}s`')
  raise "Fastlane must preserve DerivedData and report archive and upload timing"
end

unless gradle_properties.include?("org.gradle.caching=true")
  raise "Gradle build cache must be enabled for Kotlin/Native task reuse"
end

unless ci_workflow.include?("cache-read-only: false")
  raise "PR iOS CI must persist Gradle caches for Kotlin/Native task reuse"
end

unless ci_workflow.include?("Reuse cached Kotlin frameworks") &&
       ci_workflow.include?("Restore KMP framework cache") &&
       ci_workflow.include?("ios-kmp-frameworks-v3-") &&
       ci_workflow.include?("composeApp/build/xcode-frameworks/Debug") &&
       ci_workflow.include?("iosWidgetShared/build/xcode-frameworks/Debug") &&
       ci_workflow.include?("steps.kmp-framework-cache.outputs.cache-hit") &&
       ci_workflow.include?("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED") &&
       kmp_cache_script.include?("ComposeApp.framework") &&
       kmp_cache_script.include?("IosWidgetShared.framework")
  raise "Exact iOS build cache hits must skip duplicate Kotlin framework builds"
end

unless seed_workflow.include?("iOS Cache Seed") &&
       seed_workflow.include?("branches:") &&
       seed_workflow.include?("- main") &&
       seed_workflow.include?("workflow_dispatch:") &&
       seed_workflow.include?("Restore KMP framework cache") &&
       seed_workflow.include?("Save KMP framework cache") &&
       seed_workflow.include?("ios-kmp-frameworks-v3-") &&
       seed_workflow.include?("composeApp/build/xcode-frameworks/Debug") &&
       seed_workflow.include?("iosWidgetShared/build/xcode-frameworks/Debug") &&
       seed_workflow.include?("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED")
  raise "Trusted main builds must seed the shared iOS and KMP caches"
end

unless release_workflow.include?("Reuse cached Kotlin frameworks") &&
       release_workflow.include?("ios-device-build-v2-") &&
       release_workflow.include?("composeApp/build/xcode-frameworks/Release") &&
       release_workflow.include?("iosWidgetShared/build/xcode-frameworks/Release") &&
       release_workflow.include?("Restore KMP framework cache") &&
       release_workflow.include?("Save KMP framework cache") &&
       release_workflow.include?("ios-kmp-frameworks-release-v1-") &&
       release_workflow.include?("BuildProductsPath/Release-iphoneos/ComposeApp.framework") &&
       release_workflow.include?("BuildProductsPath/Release-iphoneos/IosWidgetShared.framework") &&
       release_workflow.include?("steps.kotlin-build-config.outputs.hash") &&
       release_workflow.include?("if: steps.kmp-framework-cache.outputs.cache-hit == 'true'") &&
       release_workflow.include?("IOS_REUSE_CACHED_KMP_FRAMEWORKS: ${{ steps.kmp-framework-cache.outputs.cache-hit }}") &&
       fastfile.include?('ENV["IOS_REUSE_CACHED_KMP_FRAMEWORKS"] == "true"') &&
       fastfile.include?("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED=YES")
  raise "TestFlight must reuse Kotlin frameworks when Kotlin inputs are unchanged, even if iOS app files changed"
end

unless ci_workflow.include?('-destination "generic/platform=iOS Simulator"') &&
       ci_workflow.include?("ONLY_ACTIVE_ARCH=YES") &&
       !ci_workflow.include?('-destination "platform=iOS Simulator,id=$SIMULATOR_UDID"')
  raise "PR iOS CI must build against generic/platform=iOS Simulator with ONLY_ACTIVE_ARCH=YES"
end

build_idx = ci_workflow.index("name: Build iOS host app")
stop_daemon_idx = ci_workflow.index("name: Stop Gradle daemon")
boot_idx = ci_workflow.index("name: Boot iOS simulator")
launch_idx = ci_workflow.index("name: Launch iOS app")
shutdown_idx = ci_workflow.index("name: Shutdown iOS simulator")
save_dep_idx = ci_workflow.index("name: Save iOS dependency cache")

unless build_idx && stop_daemon_idx && boot_idx && launch_idx && shutdown_idx && save_dep_idx &&
       build_idx < stop_daemon_idx &&
       stop_daemon_idx < boot_idx &&
       boot_idx < launch_idx &&
       launch_idx < shutdown_idx &&
       shutdown_idx < save_dep_idx
  raise "PR iOS CI must stop Gradle daemon and complete build before booting simulator, and shut down simulator before saving caches"
end

[ci_workflow, seed_workflow].each do |workflow|
  unless workflow.include?('GRADLE_OPTS: "-Dorg.gradle.daemon=true"') &&
         workflow.include?("Report iOS cache restore results") &&
         workflow.include?("prepare_cached_kmp_frameworks.rb iosApp/iosApp.xcodeproj/project.pbxproj --timing") &&
         workflow.include?("name: Stop Gradle daemon")
    raise "PR iOS CI and Cache Seed must enable Gradle daemon reuse, stop it after build, and report cache/KMP timing"
  end
end

unless seed_workflow.include?("schedule:") && seed_workflow.include?("cron:")
  raise "iOS Cache Seed must include a schedule trigger to prevent 7-day GitHub Actions cache expiry"
end

puts "iOS CI cache configuration test passed"

require "json"
require "open3"
require "tmpdir"

def assert_pbxproj_phases(project_source, timing:)
  Dir.mktmpdir do |dir|
    fixture = File.join(dir, "project.pbxproj")
    File.write(fixture, project_source)
    script = File.expand_path("../scripts/prepare_cached_kmp_frameworks.rb", __dir__)
    args = timing ? [fixture, "--timing"] : [fixture]
    raise "Unable to prepare Xcode phases (timing=#{timing})" unless system(RbConfig.ruby, script, *args)

    if system("which plutil >/dev/null 2>&1")
      raise "Modified pbxproj failed plutil -lint (timing=#{timing})" unless system("plutil", "-lint", "-s", fixture)
    end

    commands = File.read(fixture).scan(/shellScript = ("(?:[^"\\]|\\.)*");/).flatten.map { |line| JSON.parse(line) }
    gradle = File.join(dir, "gradlew")
    File.write(gradle, "#!/bin/sh\nprintf 'gradle called\\n'\nexit ${FAKE_GRADLE_EXIT:-0}\n")
    File.chmod(0o700, gradle)

    { "composeApp" => "ComposeApp.framework", "iosWidgetShared" => "IosWidgetShared.framework" }.each do |mod, framework|
      command = commands.find { |line| line.include?(":#{mod}:embedAndSignAppleFrameworkForXcode") }
      raise "#{mod} build phase missing (timing=#{timing})" unless command

      env = { "SRCROOT" => File.join(dir, "iosApp"), "BUILT_PRODUCTS_DIR" => dir }
      Dir.mkdir(env.fetch("SRCROOT")) unless File.directory?(env.fetch("SRCROOT"))
      Dir.mkdir(File.join(dir, framework)) unless File.directory?(File.join(dir, framework))

      output, status = Open3.capture2(env.merge("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" => "NO"), "sh", "-c", command)
      raise "Missing Gradle invocation (timing=#{timing})" unless status.success? && output.include?("gradle called")

      if timing
        unless output.include?("KMP_TIMING module=#{mod} event=start") &&
               output.match?(/KMP_TIMING module=#{mod} event=end seconds=\d+ status=0/)
          raise "Missing uncached stage timing for #{mod}"
        end

        output, status = Open3.capture2(
          env.merge("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" => "NO", "FAKE_GRADLE_EXIT" => "17"),
          "sh", "-c", command
        )
        unless status.exitstatus == 17 && output.match?(/KMP_TIMING module=#{mod} event=end seconds=\d+ status=17/)
          raise "Kotlin failure status was not preserved for #{mod}"
        end
      end

      output, status = Open3.capture2(env.merge("OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" => "YES"), "sh", "-c", command)
      unless status.success? && output.include?("Reusing cached #{framework}") && !output.include?("gradle called")
        raise "Exact cache hit must not call Gradle for #{mod} (timing=#{timing})"
      end
    end
  end
end

pbxproj_source = File.read(File.join(repo_root, "iosApp/iosApp.xcodeproj/project.pbxproj"))
assert_pbxproj_phases(pbxproj_source, timing: true)
assert_pbxproj_phases(pbxproj_source, timing: false)
puts "iOS build phase timing test passed"
