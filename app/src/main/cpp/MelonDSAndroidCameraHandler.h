#ifndef MELONDSANDROIDCAMERAHANDLER_H
#define MELONDSANDROIDCAMERAHANDLER_H

#include <jni.h>
#include <AndroidCameraHandler.h>
#include "JniEnvHandler.h"
#include "types.h"

using namespace melonDS;

class MelonDSAndroidCameraHandler : public MelonDSAndroid::AndroidCameraHandler {
private:
    const int BUFFER_SIZE = 640 * 480 * 2;

    JniEnvHandler* jniEnvHandler;
    jobject cameraManager;
    // Cached JNI handles — captureFrame() runs on the emu thread at game capture rate (~15-30 Hz).
    jmethodID startCameraMethodId;
    jmethodID stopCameraMethodId;
    jmethodID captureFrameMethodId;
    // Reusable byte buffer so we don't allocate/free a jbyteArray per captured frame.
    jbyteArray captureBuffer;

public:
    MelonDSAndroidCameraHandler(JniEnvHandler* jniEnvHandler, jobject cameraManager);
    void startCamera(int camera);
    void stopCamera(int camera);
    void captureFrame(int camera, u32* frameBuffer, int width, int height, bool isYuv);
    virtual ~MelonDSAndroidCameraHandler();
};

#endif //MELONDSANDROIDCAMERAHANDLER_H
