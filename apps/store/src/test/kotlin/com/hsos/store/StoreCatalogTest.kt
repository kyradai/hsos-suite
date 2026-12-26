package com.hsos.store
import org.junit.Assert.assertEquals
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
}
