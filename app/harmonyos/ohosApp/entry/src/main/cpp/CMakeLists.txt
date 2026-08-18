# the minimum version of CMake.
cmake_minimum_required(VERSION 3.4.1)
project(LetsgoKuiklyEntry)

set(NATIVERENDER_ROOT_PATH ${CMAKE_CURRENT_SOURCE_DIR})

if (DEFINED PACKAGE_FIND_FILE)
    include(${PACKAGE_FIND_FILE})
endif ()

include_directories(${NATIVERENDER_ROOT_PATH}
        ${NATIVERENDER_ROOT_PATH}/include)

# render 引擎 so (ohpm 包 @kuikly-open/render 自带, libs/<arch>/libkuikly.so)
# 候选1: entry/oh_modules 下 (DevEco 标准 hoisting)
# 候选2: ohosApp/oh_modules/.ohpm 下 (ohpm 版本化缓存)
set(KUIKLY_RENDER_SO "${NATIVERENDER_ROOT_PATH}/../../../oh_modules/@kuikly-open/render/libs/${OHOS_ARCH}/libkuikly.so")
if (NOT EXISTS ${KUIKLY_RENDER_SO})
    set(KUIKLY_RENDER_SO "${NATIVERENDER_ROOT_PATH}/../../../../oh_modules/.ohpm/@kuikly-open+render@2.21.0/oh_modules/@kuikly-open/render/libs/${OHOS_ARCH}/libkuikly.so")
endif()
message(STATUS "KUIKLY_RENDER_SO = ${KUIKLY_RENDER_SO}")

# 业务代码 libshared.so (K/N 编译产物, 拷贝自 shared/build/bin/ohosArm64/)
# 位置: entry/libs/<arch>/libshared.so (DevEco 三方 .so 约定目录)
add_library(kuikly_render SHARED IMPORTED)
set_target_properties(kuikly_render
        PROPERTIES
        IMPORTED_LOCATION ${KUIKLY_RENDER_SO})

add_library(kuikly_shared SHARED IMPORTED)
set_target_properties(kuikly_shared
        PROPERTIES
        IMPORTED_LOCATION ${NATIVERENDER_ROOT_PATH}/../../../libs/${OHOS_ARCH}/libshared.so)

add_library(entry SHARED napi_init.cpp)
target_link_libraries(entry PUBLIC libace_napi.z.so libhilog_ndk.z.so kuikly_shared kuikly_render)
