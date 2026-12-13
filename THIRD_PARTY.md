# Third-party components

Shadowboard packages PurpleI2P's Android standalone i2pd executable, release 3.0.0. i2pd and i2pd-android are BSD-3-Clause projects. The build script downloads the official release and verifies its published SHA-256 before packaging; it also retrieves both projects' license texts. Upstream native build dependencies include Boost (Boost Software License), OpenSSL (Apache-2.0 for 3.x), miniupnpc (BSD), and the Android NDK C++ runtime (LLVM licensing). This notice does not establish complete redistribution compliance. Upstream component licenses and notices apply.

- https://github.com/PurpleI2P/i2pd-android/releases/tag/3.0.0
- https://github.com/PurpleI2P/i2pd-android/tree/3.0.0
- https://github.com/PurpleI2P/i2pd/tree/3.0.0
- https://github.com/PurpleI2P/i2pd-android/blob/3.0.0/binary/jni/Application.mk
- https://github.com/PurpleI2P/i2pd-android/blob/3.0.0/contrib/binary_pack/build-archive

Release binary ZIP SHA-256: 38b7ab84347153bd048134d6d2a13a7582a70b0c90d2e63261608223e752b9d6.

ZXing Core 3.5.3 (Apache-2.0) provides local QR encoding and decoding. Source: https://github.com/zxing/zxing/tree/zxing-3.5.3. Maven artifact: https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar. SHA-256: 8d8064c1636fdaef7189dd9055c7d59950a8940a12f2293956446ec3c109fd82. The build preserves license and notice files from the artifact where present.
