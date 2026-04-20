package com.ptit.clone.service;

import org.springframework.stereotype.Service;

/**
 * Tính Grid ID theo phương pháp tương đương S2 Geometry Level 14.
 *
 * S2 level 14 ≈ cell size ~0.6km × 0.6km.
 * Ta xấp xỉ bằng cách snap tọa độ vào lưới 0.005° (~555m mỗi ô),
 * kết hợp hai giá trị thành một long ID duy nhất.
 *
 * Công thức:
 *   latCell = round(lat / 0.005)
 *   lngCell = round(lng / 0.005)
 *   gridId  = "lat:{latCell}:lng:{lngCell}"
 *
 * Ví dụ: lat=21.0285, lng=105.8542
 *   latCell = round(21.0285 / 0.005) = round(4205.7) = 4206
 *   lngCell = round(105.8542 / 0.005) = round(21170.84) = 21171
 *   gridId = "lat:4206:lng:21171"
 */
@Service
public class GridService {

    private static final double CELL_SIZE_DEGREES = 0.005;

    /**
     * Trả về gridId dạng String dùng làm Redis key suffix.
     * Key đầy đủ: surge:{gridId}
     */
    public String computeGridId(double lat, double lng) {
        long latCell = Math.round(lat / CELL_SIZE_DEGREES);
        long lngCell = Math.round(lng / CELL_SIZE_DEGREES);
        return "lat:" + latCell + ":lng:" + lngCell;
    }

    /**
     * Redis key hoàn chỉnh cho surge cache.
     */
    public String surgeKey(double lat, double lng) {
        return "surge:" + computeGridId(lat, lng);
    }
}
