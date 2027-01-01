#include <jni.h>
#include <string>
#include <android/log.h>
#include <android/native_window_jni.h>
#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <vulkan/vulkan.h>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "FarCryNative", __VA_ARGS__)

// =========================================================================
// [منطقة التعديلات المعزولة - أضف دوالك الجديدة هنا دون أي تعارض]
// =========================================================================
namespace {
    void RunCustomAdditions(const char* gamePath) {
        // السطر الجديد: يطبع رسالة تأكيد ومسار ملفات اللعبة في Logcat
        LOGI("Custom additions loaded successfully! Game path: %s", gamePath);
        
        // يمكنك إضافة أي كود جديد خاص بك هنا مستقبلاً
    }
}
// =========================================================================

extern "C" JNIEXPORT jboolean JNICALL
Java_com_port_farcrynative_MainActivity_isVulkanSupported(JNIEnv* env, jobject thiz) {
    VkApplicationInfo appInfo{};
    appInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
    appInfo.apiVersion = VK_API_VERSION_1_0;

    VkInstanceCreateInfo createInfo{};
    createInfo.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
    createInfo.pApplicationInfo = &appInfo;

    VkInstance instance;
    if (vkCreateInstance(&createInfo, nullptr, &instance) == VK_SUCCESS) {
        vkDestroyInstance(instance, nullptr);
        return JNI_TRUE;
    }
    return JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_port_farcrynative_MainActivity_initEngine(JNIEnv* env, jobject thiz, jstring game_path, jobject surface) {
    ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
    if (!window) return;

    // تهيئة عرض مبدئية OpenGL ES 3.0
    EGLDisplay display = eglGetDisplay(EGL_DEFAULT_DISPLAY);
    eglInitialize(display, nullptr, nullptr);

    const EGLint attribs[] = {
        EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
        EGL_SURFACE_TYPE, EGL_WINDOW_BIT,
        EGL_BLUE_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_RED_SIZE, 8,
        EGL_NONE
    };
    EGLConfig config;
    EGLint numConfigs;
    eglChooseConfig(display, attribs, &config, 1, &numConfigs);

    EGLSurface eglSurface = eglCreateWindowSurface(display, config, window, nullptr);
    const EGLint ctxAttribs[] = { EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE };
    EGLContext context = eglCreateContext(display, config, EGL_NO_CONTEXT, ctxAttribs);

    eglMakeCurrent(display, eglSurface, eglSurface, context);

    // للتأكد من عمل الشاشة (رسم لون أزرق استوائي Far Cry كشعار مبسط)
    glClearColor(0.0f, 0.45f, 0.65f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT);
    eglSwapBuffers(display, eglSurface);

    LOGI("Far Cry 1 Native Engine initialized on ARMv7!");

    // ---> السطر الجديد لاستدعاء إضافاتك بأمان <---
    const char* rawPath = env->GetStringUTFChars(game_path, nullptr);
    RunCustomAdditions(rawPath);
    env->ReleaseStringUTFChars(game_path, rawPath);
}
