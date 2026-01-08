package com.recipes.recipes_cuisine.Model;

public class IconOption {
    private String value; // Giá trị lưu vào cơ sở dữ liệu (tên tệp)
    private String displayName; // Tên hiển thị trong dropdown
    private String imagePath; // Đường dẫn hình ảnh đầy đủ

    public IconOption(String value, String displayName, String imagePath) {
        this.value = value;
        this.displayName = displayName;
        this.imagePath = imagePath;
    }

    public String getValue() { return value; }
    public String getDisplayName() { return displayName; }
    public String getImagePath() { return imagePath; }
}