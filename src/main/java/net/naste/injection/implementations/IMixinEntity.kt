/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.injection.implementations

interface IMixinEntity {
	var lerpX: Double
	var lerpY: Double
	var lerpZ: Double
	var trueX: Double
	var trueY: Double
	var trueZ: Double
	var truePos: Boolean
}