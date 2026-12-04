package zone.vgs.khoa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LuatTreTest {
    private val yt = "com.google.android.youtube.tv"

    private fun trongMuc(b: LuatTre.Bai, max: Int) {
        assertTrue(b.a in 0..max); assertTrue(b.b in 0..max); assertTrue(b.dung in 0..max)
        assertEquals(if (b.op == '+') b.a + b.b else b.a - b.b, b.dung)
        assertTrue(b.dung >= 0)
        assertEquals(3, b.sai.toSet().size)
        assertFalse(b.dung in b.sai)
        b.sai.forEach { assertTrue(it in 0..max) }
        assertEquals(4, b.dapAn(1L).toSet().size)
        assertTrue(b.dung in b.dapAn(1L))
    }

    @Test fun muc10_khongVuot10() {
        repeat(30) { s ->
            val b = LuatTre.sinh(10, s.toLong(), null)
            trongMuc(b, 10)
            if (b.op == '+') assertTrue(b.dung <= 10)
        }
    }

    @Test fun muc20_coBaiQua10_vaTrongPhamVi() {
        var coTru = false
        for (s in 0..40) {
            val qua = LuatTre.sinhLoai(20, "qua10", s.toLong())
            trongMuc(qua, 20)
            assertTrue(LuatTre.qua10(qua))
            if (qua.op == '-') coTru = true
        }
        assertTrue(coTru)
        assertTrue((0..63).any { LuatTre.qua10(LuatTre.sinh(20, it.toLong(), null)) })
        repeat(20) { s -> trongMuc(LuatTre.sinh(20, s.toLong(), null), 20) }
    }

    @Test fun muc100_coNho_vaTrongPhamVi() {
        val nho = LuatTre.sinhLoai(100, "nho", 1L)
        trongMuc(nho, 100)
        assertTrue(LuatTre.coNho(nho))
        assertTrue((0..63).any { LuatTre.coNho(LuatTre.sinh(100, it.toLong(), null)) })
        repeat(20) { s -> trongMuc(LuatTre.sinh(100, s.toLong(), null), 100) }
    }

    @Test fun muc40_trongPhamVi_bonDapAn() {
        repeat(20) { s -> trongMuc(LuatTre.sinh(40, s.toLong(), null), 40) }
        assertEquals(40, LuatTre.doc("""{"mucToan":40,"giuBaiSai":true}""").mucToan)
        assertTrue(LuatTre.doc("""{"mucToan":40,"giuBaiSai":true}""").giuBaiSai)
        assertEquals(10, LuatTre.doc("""{"mucToan":4}""").mucToan)
        assertEquals(100, LuatTre.doc("""{"mucToan":150}""").mucToan)
        assertFalse(LuatTre.doc("""{"mucToan":40}""").giuBaiSai)
    }

    @Test fun giuBaiSai_phaiDungHetQueue() {
        val a = LuatTre.sinh(10, 1L, null)
        val b = LuatTre.sinh(10, 2L, a)
        val c = LuatTre.sinh(10, 3L, b)
        var p = LuatTre.moPhien(a)
        p = LuatTre.traLoi(p, false, b, true)!!
        assertEquals(2, p.bai.size)
        assertEquals(b, p.hien())
        p = LuatTre.traLoi(p, false, c, true)!!
        assertEquals(3, p.bai.size)
        p = LuatTre.traLoi(p, true, c, true)!!
        assertEquals(2, p.bai.size)
        p = LuatTre.traLoi(p, true, p.hien(), true)!!
        assertEquals(1, p.bai.size)
        assertEquals(null, LuatTre.traLoi(p, true, p.hien(), true))
    }

    @Test fun khongGiu_saiThiDoiBai_dungLaXong() {
        val a = LuatTre.sinh(10, 1L, null)
        val b = LuatTre.sinh(10, 2L, a)
        val sauSai = LuatTre.traLoi(LuatTre.moPhien(a), false, b, false)!!
        assertEquals(1, sauSai.bai.size)
        assertEquals(b, sauSai.hien())
        assertEquals(null, LuatTre.traLoi(sauSai, true, b, false))
    }

    @Test fun chonSai_raPhepKhac() {
        val cu = LuatTre.sinh(10, 1L, null)
        val moi = LuatTre.sinh(10, 2L, cu)
        assertFalse(moi.a == cu.a && moi.b == cu.b && moi.op == cu.op)
    }

    @Test fun doc_hong_thiTat() {
        val c = LuatTre.doc("{")
        assertFalse(c.treBat)
        assertFalse(LuatTre.locDuoc(c.copy(coPin = true)))
    }

    @Test fun chuaPin_khongBat() {
        val c = LuatTre.doc("""{"treBat":false}""").copy(coPin = false)
        assertNull(LuatTre.bat(c))
        assertFalse(LuatTre.locDuoc(c))
    }

    @Test fun bat_vaoModeTre_vaGiuTuyChonDaSua() {
        val c = LuatTre.doc("""{"treBat":false,"phutToan":15,"mucToan":20,"appChoPhep":["$yt","com.netflix.ninja"]}""").copy(coPin = true)
        val bat = LuatTre.bat(c)!!
        assertTrue(bat.treBat)
        assertEquals("tre", bat.treMode)
        assertEquals(15, bat.phutToan)
        assertEquals(20, bat.mucToan)
        assertTrue(LuatTre.locDuoc(bat))
        val phu = LuatTre.sangPhuHuynh(bat)
        assertEquals("phuHuynh", phu.treMode)
        assertFalse(LuatTre.locDuoc(phu))
        assertEquals("phuHuynh", LuatTre.doc(LuatTre.ghiTre(null, phu)).treMode)
        assertEquals("tre", LuatTre.veTre(phu).treMode)
        assertFalse(LuatTre.tat(phu).treBat)
    }

    @Test fun thieuYoutubeDangCai_thiThemLai() {
        val c = LuatTre.doc("""{"appChoPhep":["com.netflix.ninja"]}""")
        val h = LuatTre.hienThi(c, setOf(yt))
        assertTrue(yt in h.app)
        assertTrue("com.netflix.ninja" in h.app)
    }

    @Test fun dongHo_chiTangKhiYoutubeTruoc_vaConSauKhiDoc() {
        var d = LuatTre.DongHo(0, false)
        d = LuatTre.cong(d, youtubeTruoc = false, them = 15)
        assertEquals(0, d.giay)
        d = LuatTre.cong(d, youtubeTruoc = true, them = 15)
        assertEquals(15, d.giay)
        assertFalse(LuatTre.denLuc(d, 30))
        d = LuatTre.cong(d, true, 30 * 60 - 15)
        assertTrue(LuatTre.denLuc(d, 30))
        d = LuatTre.moBai(d)
        assertEquals(30 * 60, LuatTre.cong(d, true, 15).giay)
        val lai = LuatTre.docDongHo(LuatTre.ghiDongHo(d))
        assertEquals(d.giay, lai.giay)
        assertTrue(lai.dangChoBai)
        assertEquals(0, LuatTre.dungBai(d).giay)
        assertFalse(LuatTre.dungBai(d).dangChoBai)
    }

    @Test fun gopJson_giuKhoaTreKhiLuuGio() {
        val cu = """{"bat":true,"treBat":true,"treMode":"tre","phutToan":15,"khung":[]}"""
        val gop = LuatTre.gopJson(cu, """{"bat":false,"khung":[]}""")!!
        assertTrue(LuatTre.doc(gop).treBat)
        assertEquals(15, LuatTre.doc(gop).phutToan)
        assertNull(LuatTre.gopJson(cu, "{"))
    }
}
