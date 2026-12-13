cmake_minimum_required(VERSION 3.22.1)
project(mediaenchancer_ncnn)

add_library(mediaenchancer_ncnn SHARED mediaenchancer_ncnn.cpp)

find_library(log-lib log)
target_link_libraries(mediaenchancer_ncnn ${log-lib})