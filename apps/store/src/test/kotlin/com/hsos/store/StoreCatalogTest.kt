package com.hsos.store

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreCatalogTest {
 @Test fun catalogIdsAreUnique() { val ids=initialCatalog.map { it.id }; assertEquals(ids.size,ids.toSet().size) }
 @Test fun searchMatchesNameAndDescriptionCaseInsensitively() {
  assertEquals(listOf("writer"),filterCatalog(initialCatalog,"WRITER",null).map { it.id })
  assertEquals(listOf("share"),filterCatalog(initialCatalog,"Sharesheet",null).map { it.id })
  assertEquals(listOf("tasks"),filterCatalog(initialCatalog,"priorities",null).map { it.id })
 }
 @Test fun categoryFilterOnlyReturnsSelectedCategory() {
  val result=filterCatalog(initialCatalog,"","Office"); assertTrue(result.isNotEmpty()); assertTrue(result.all { it.category=="Office" })
 }
 @Test fun emptySearchReturnsWholeCatalog() { assertEquals(initialCatalog.size,filterCatalog(initialCatalog,"  ",null).size) }
 @Test fun fullCatalogueContainsEveryApplication() {
  assertEquals(83,initialCatalog.size); assertTrue(initialCatalog.any { it.id=="phone" }); assertTrue(initialCatalog.none { it.id=="meet" })
  assertTrue(initialCatalog.any { it.id=="private-browser" }); assertTrue(initialCatalog.any { it.id=="clipboard" })
 }
 @Test fun integrationShellsAreNotShownAsInstallable() {
  val phone=initialCatalog.single { it.id=="phone" }; assertEquals(AppAvailability.INTEGRATION_SHELL,phone.availability); assertTrue(phone.isEssential)
 }
 @Test fun webCatalogueHasUniqueIdsAndAuroraStore() {
  val ids=initialWebCatalog.map { it.id }
  assertEquals(ids.size, ids.toSet().size)
  assertTrue(initialWebCatalog.any { it.id=="aurora-store" && it.packageName=="com.aurora.store" })
 }
 @Test fun webCatalogueIncludesChosenExternalServices() {
  val ids=initialWebCatalog.map { it.id }.toSet()
  assertTrue(ids.containsAll(setOf("proton-mail-web","gmail-web","calendar-web","drive-web","meet-web","youtube-music-web","maps-web","osm-web")))
 }
 @Test fun webCatalogueSearchAndCategoryFilteringWork() {
  assertEquals(listOf("proton-mail-web"),filterWebCatalog(initialWebCatalog,"proton",null).map { it.id })
  assertTrue(filterWebCatalog(initialWebCatalog,"","External stores").all { it.type==StoreWebEntryType.EXTERNAL_STORE })
 }
 @Test fun releaseAssetsUseTheNamesPublishedByTheBuildWorkflow() {
  assertEquals("phone-release.apk",StoreRelease.assetFileName("phone"))
  assertEquals("store-release.apk",StoreRelease.assetFileName("store"))
 }
 @Test fun latestReleaseParserMapsApkAssetsByName() {
  val release=StoreRelease.fromJson(JSONObject("""{"name":"HSOS build","tag_name":"hsos-suite-build-123-1","html_url":"https://github.com/kyradai/hsos-suite/releases/tag/test","published_at":"2026-12-26T10:00:00Z","assets":[{"name":"phone-release.apk","browser_download_url":"https://github.com/kyradai/hsos-suite/releases/download/test/phone-release.apk"},{"name":"notes-release.apk","browser_download_url":"https://github.com/kyradai/hsos-suite/releases/download/test/notes-release.apk"}]}"""))
  assertEquals("hsos-suite-build-123-1",release.tagName)
  assertTrue(release.downloadUrlFor("phone")!!.endsWith("/phone-release.apk"))
  assertNull(release.downloadUrlFor("camera"))
 }
}