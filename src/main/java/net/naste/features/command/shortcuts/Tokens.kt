/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.command.shortcuts

open class Token

class Literal(val literal: String) : Token()

class StatementEnd : Token()
