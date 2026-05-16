#include "MelonDSAndroidCameraHandler.h"

MelonDSAndroidCameraHandler::MelonDSAndroidCameraHandler(JniEnvHandler* jniEnvHandler, jobject cameraManager) : jniEnvHandler(jniEnvHandler), cameraManager(cameraManager)
{
    JNIEnv* env = jniEnvHandler->getCurrentThreadEnv();
    jclass cameraManagerClass = env->GetObjectClass(cameraManager);
    startCameraMethodId = env->GetMethodID(cameraManagerClass, "startCamera", "(I)V");
    stopCameraMethodId = env->GetMethodID(cameraManagerClass, "stopCamera", "(I)V");
    captureFrameMethodId = env->GetMethodID(cameraManagerClass, "captureFrame", "(I[BIIZ)V");
    env->DeleteLocalRef(cameraManagerClass);

    jbyteArray localBuffer = env->NewByteArray(BUFFER_SIZE);
    captureBuffer = (jbyteArray) env->NewGlobalRef(localBuffer);
    env->DeleteLocalRef(localBuffer);
}

void MelonDSAndroidCameraHandler::startCamera(int camera)
{
    JNIEnv* env = jniEnvHandler->getCurrentThreadEnv();
    env->CallVoidMethod(cameraManager, startCameraMethodId, camera);
}

void MelonDSAndroidCameraHandler::stopCamera(int camera)
{
    JNIEnv* env = jniEnvHandler->getCurrentThreadEnv();
    env->CallVoidMethod(cameraManager, stopCameraMethodId, camera);
}

void MelonDSAndroidCameraHandler::captureFrame(int camera, u32* frameBuffer, int width, int height, bool isYuv)
{
    JNIEnv* env = jniEnvHandler->getCurrentThreadEnv();
    env->CallVoidMethod(cameraManager, captureFrameMethodId, camera, captureBuffer, width, height, isYuv);
    env->GetByteArrayRegion(captureBuffer, 0, BUFFER_SIZE, (jbyte*) frameBuffer);
}

MelonDSAndroidCameraHandler::~MelonDSAndroidCameraHandler()
{
    if (captureBuffer != nullptr) {
        JNIEnv* env = jniEnvHandler->getCurrentThreadEnv();
        env->DeleteGlobalRef(captureBuffer);
        captureBuffer = nullptr;
    }
}
