#!/bin/sh
#
# Gradle start-up script
#
# Resolve links: $0 may be a link
appname=$0
# Need this for relative symlinks.
while [ -h "$appname" ] ; do
    ls=`ls -ld "$appname"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        appname="$link"
    else
        appname=`dirname "$appname"`/$link
    fi
done
SAVED="`pwd`"
cd "`dirname "$appname"`/" >/dev/null
appname="`basename "$appname"`"
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD=maximum
warn () { echo "$*"; }
die () { echo "$*"; exit 1; }
# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
case "`uname`" in
  CYGWIN* ) cygwin=true ;;
  Darwin* ) darwin=true ;;
  MINGW* ) msys=true ;;
esac
# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi
exec "$JAVACMD" -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" "$@"
