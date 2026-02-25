#!/usr/bin/env bash
# Build and run SmartBookingDemo on the configured iOS simulator.
# Default: iPhone 16 (iOS 18.4). Override in .destination or pass -destination.
set -e
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

if [ -n "$1" ] && [ "$1" = "-destination" ] && [ -n "$2" ]; then
  DEST="$2"
elif [ -f "$SCRIPT_DIR/.destination" ]; then
  DEST=$(grep -v '^#' "$SCRIPT_DIR/.destination" | grep 'platform=iOS Simulator' | head -1 | sed 's/[[:space:]]*$//' | tr -d '\r')
fi
if [ -z "$DEST" ]; then
  # Fallback: iPhone 16 or first available iPhone simulator
  DEST="platform=iOS Simulator,name=iPhone 16,OS=18.4"
fi

echo "Destination: $DEST"

# Build framework if needed
FRAMEWORK_DIR="$SCRIPT_DIR/../shared/build/bin/iosSimulatorArm64/debugFramework"
if [ ! -d "$FRAMEWORK_DIR/SmartBookingSDK.framework" ]; then
  echo "Building SmartBookingSDK framework..."
  (cd "$SCRIPT_DIR/../.." && ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 --no-daemon)
fi

xcodebuild -project SmartBookingDemo.xcodeproj -scheme SmartBookingDemo \
  -destination "$DEST" \
  -configuration Debug \
  build "$@"

echo "Build succeeded. Open the project in Xcode and press Run (⌘R) to launch on $DEST"
