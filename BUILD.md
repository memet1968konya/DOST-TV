DOST TV 4.0 (43)

The signed test build is stored in ordered binary parts. The release workflow joins them and checks the package ID, certificate, version and SHA-256 before publishing. Private keys are not in the repository.

For the unsigned original package use JDK 17, Android SDK 35, build tools 35.0.0, apktool 2.11.1 and python3 prepare.py DOST-TV.apk with the original 3.9 APK. For the parallel test build use apphosts.ibo39.dost.dnstest and the label DOST TV DNS Test. Do not mix package names or signing keys across updates.
