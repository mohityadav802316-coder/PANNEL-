#include <jni.h>
#include <string>

#include "core_engine.hpp"

namespace {

std::string jstringToStd(JNIEnv* env, jstring value) {
    if (!value) return "";
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (!chars) return "";
    std::string out(chars);
    env->ReleaseStringUTFChars(value, chars);
    return out;
}

jstring stdToJstring(JNIEnv* env, const std::string& value) {
    return env->NewStringUTF(value.c_str());
}

} // namespace

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_example_engine_NativeEngineBridge_nativeInit(JNIEnv*, jobject) {
    return vgl::CoreEngine::instance().initialize() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_example_engine_NativeEngineBridge_nativeGetStatusSnapshot(JNIEnv* env, jobject) {
    return stdToJstring(env, vgl::CoreEngine::instance().getStatusSnapshot());
}

JNIEXPORT jstring JNICALL
Java_com_example_engine_NativeEngineBridge_nativeGetFeatures(JNIEnv* env, jobject) {
    return stdToJstring(env, vgl::CoreEngine::instance().getFeaturesSerialized());
}

JNIEXPORT jboolean JNICALL
Java_com_example_engine_NativeEngineBridge_nativeSetFeatureEnabled(
    JNIEnv* env,
    jobject,
    jstring featureId,
    jboolean enabled
) {
    const std::string id = jstringToStd(env, featureId);
    return vgl::CoreEngine::instance().setFeatureEnabled(id, enabled == JNI_TRUE) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_example_engine_NativeEngineBridge_nativeGetConfig(JNIEnv* env, jobject) {
    return stdToJstring(env, vgl::CoreEngine::instance().getAllConfigSerialized());
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeSetConfig(
    JNIEnv* env,
    jobject,
    jstring key,
    jstring value
) {
    vgl::CoreEngine::instance().setConfig(jstringToStd(env, key), jstringToStd(env, value));
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeResetConfig(JNIEnv*, jobject) {
    vgl::CoreEngine::instance().resetConfigDefaults();
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeOnToggleActivation(
    JNIEnv*,
    jobject,
    jboolean permissionsGranted
) {
    vgl::CoreEngine::instance().onToggleActivation(permissionsGranted == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeOnReturnFromContact(JNIEnv*, jobject) {
    vgl::CoreEngine::instance().onReturnFromContactActivity();
}

JNIEXPORT jstring JNICALL
Java_com_example_engine_NativeEngineBridge_nativeGetLogs(JNIEnv* env, jobject) {
    return stdToJstring(env, vgl::CoreEngine::instance().getLogsSerialized());
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeAppendLog(
    JNIEnv* env,
    jobject,
    jstring level,
    jstring tag,
    jstring message
) {
    vgl::CoreEngine::instance().appendLog(
        jstringToStd(env, level),
        jstringToStd(env, tag),
        jstringToStd(env, message)
    );
}

JNIEXPORT void JNICALL
Java_com_example_engine_NativeEngineBridge_nativeClearLogs(JNIEnv*, jobject) {
    vgl::CoreEngine::instance().clearLogs();
}

} // extern "C"
