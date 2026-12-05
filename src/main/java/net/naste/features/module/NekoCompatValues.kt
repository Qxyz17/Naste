package net.naste.features.module

// Neko 写 bool(name, false)，直接转发给水影的 boolean()，返回类型自动推断
fun <M : Module> M.bool(name: String, def: Boolean) = this.boolean(name, def)