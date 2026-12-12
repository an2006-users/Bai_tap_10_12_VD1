package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE")
class LoginTests {

    @Autowired
    MockMvc mvc;

    @Test
    void chuaDangNhapThiChuyenVeLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void dangNhapBangUsername() throws Exception {
        mvc.perform(formLogin("/login").user("quantri").password("QuanTri@2026"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void dangNhapBangEmail() throws Exception {
        mvc.perform(formLogin("/login").user("sinhvien01@uteshop.vn").password("SinhVien@123"))
                .andExpect(authenticated().withUsername("sinhvien01").withRoles("USER"));
    }

    @Test
    void saiMatKhau() throws Exception {
        mvc.perform(formLogin("/login").user("quantri").password("123456"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    void taiKhoanBiKhoa() throws Exception {
        mvc.perform(formLogin("/login").user("bikhoa").password("BiKhoa@123"))
                .andExpect(unauthenticated());
    }

    @Test
    void headerHienFullNameVaUserBiChanAdmin() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc
                .perform(formLogin("/login").user("sinhvien01").password("SinhVien@123"))
                .andReturn().getRequest().getSession();
        mvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lê Minh An")))
                .andExpect(content().string(containsString("/images/user.svg")));
        mvc.perform(get("/admin/users").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminXemDanhSachUser() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc
                .perform(formLogin("/login").user("quantri@uteshop.vn").password("QuanTri@2026"))
                .andReturn().getRequest().getSession();
        mvc.perform(get("/admin/users").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sinhvien01@uteshop.vn")));
    }
}
