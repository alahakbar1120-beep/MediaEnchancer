#include <jni.h>
#include <android/bitmap.h>
#include <android/log.h>

#define LOG_TAG "MediaEnchancerNCNN"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

extern "C" JNIEXPORT jboolean JNICALL
Java_com_mediaenchancer_ncnn_NcnnEnhancer_init(JNIEnv* env, jclass clazz, jstring modelPath, jboolean useVulkan) {
    LOGI("init called");
    return JNI_TRUE;
}

extern "C" JNIEXPORT jobject JNICALL
Java_com_mediaenchancer_ncnn_NcnnEnhancer_enhance(JNIEnv* env, jclass clazz, jobject input, jint scale, jint noise, jint quality, jfloat sharpness) {
    return nullptr;
}