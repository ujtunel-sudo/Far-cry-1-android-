cmake_minimum_required(VERSION 3.22.1)
project("farcry_native")

add_library(farcry_native SHARED
    engine_core.cpp
)

find_library(android-lib android)
find_library(log-lib log)
find_library(egl-lib EGL)
find_library(gles3-lib GLESv3)
find_library(vulkan-lib vulkan)

target_link_libraries(farcry_native
    ${android-lib}
    ${log-lib}
    ${egl-lib}
    ${gles3-lib}
    ${vulkan-lib}
)
