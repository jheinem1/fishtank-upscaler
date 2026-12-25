cmake_minimum_required(VERSION 3.15)
project(SuperResolution)

# This fork builds the core library (JNI and glslang) and the FSR library, on 64-bit Linux only.
if(NOT CMAKE_SYSTEM_NAME STREQUAL "Linux")
    message(FATAL_ERROR "Only 64-bit Linux is supported, not ${CMAKE_SYSTEM_NAME}")
endif()
set(LIB_PLATFORM "linux64")
set(ON_LINUX ON)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if(NOT CMAKE_BUILD_TYPE)
    set(CMAKE_BUILD_TYPE Release CACHE STRING "Build type" FORCE)
endif()
if(CMAKE_BUILD_TYPE STREQUAL "Debug")
    set(SR_BUILD_TYPE "debug")
elseif(CMAKE_BUILD_TYPE STREQUAL "Release")
    set(SR_BUILD_TYPE "release")
else()
    message(FATAL_ERROR "CMAKE_BUILD_TYPE must be Debug or Release")
endif()

# Set this explicitly for a reproducible build. The default is the build time.
# Modules add it per target so that it does not leak into the SDK.
if(NOT DEFINED SRLIB_VERSION)
    string(TIMESTAMP SRLIB_VERSION "%Y%m%d_%H%M%S")
endif()

foreach(OUTPUTCONFIG DEBUG RELEASE)
    set(CMAKE_RUNTIME_OUTPUT_DIRECTORY_${OUTPUTCONFIG} "${PROJECT_SOURCE_DIR}/output/bin")
    set(CMAKE_LIBRARY_OUTPUT_DIRECTORY_${OUTPUTCONFIG} "${PROJECT_SOURCE_DIR}/output/lib")
    set(CMAKE_ARCHIVE_OUTPUT_DIRECTORY_${OUTPUTCONFIG} "${PROJECT_SOURCE_DIR}/output/lib")
endforeach()

# Same flags as upstream, so that the FSR library is compiled as the tested one was.
add_compile_options(-Wall)
if(CMAKE_BUILD_TYPE STREQUAL "Debug")
    add_compile_options(-O3 -g1)
else()
    add_compile_options(-O3 -g0 -ffunction-sections -fdata-sections -flto)
    add_link_options(-fuse-ld=lld -flto -Wl,--gc-sections -s)
endif()

include_directories(
    ${PROJECT_SOURCE_DIR}/third_party
    ${PROJECT_SOURCE_DIR}/third_party/jni
)

add_subdirectory("SRNativeMain")
add_subdirectory("SRNativeFSR")
