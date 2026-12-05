package net.naste.features.module

// Category 是枚举类，没有 Companion，直接顶层扩展属性
val Category.NEKO: Category
    get() = Category.COMBAT

val Category.ADDONS: Category
    get() = Category.PLAYER