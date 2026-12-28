# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

## [0.2.0] - 2026-12-28

### Added
- Signed APK in the GitHub releases.
- Closes the video preview that opens when you press and hold a video in Instagram Explore.
- Chats-only switch for Instagram: it opens on your chats and leaves the other tabs. Off by default.
- Daily limit: allows 5, 10, 15 or 30 minutes of short videos a day before it starts leaving them. Off by default.
- Bank pause: turns the service off when you open one of the apps you choose, and reminds you to turn it back on. With a permission granted once over adb, it comes back by itself after about 5 minutes.

### Changed
- Renamed from Sem Curtos to Feed Exit. The application ID is now `com.feedexit`, so Android installs it as a new app: uninstall the old one and turn the accessibility switch on again.
- Videos opened from an Instagram chat stay open. A switch in the app turns this off.

### Fixed
- The status screen now follows the service itself, so it no longer shows the wrong state.

## [0.1.0] - 2026-12-27

### Added
- Accessibility service that leaves Reels on Instagram and Shorts on YouTube.
- Same for Shorts, Reels, TikTok and Kwai addresses opened in Brave or Chrome.
- Returns to the home screen when TikTok or Kwai opens.
- Status screen with a shortcut to the accessibility settings.
