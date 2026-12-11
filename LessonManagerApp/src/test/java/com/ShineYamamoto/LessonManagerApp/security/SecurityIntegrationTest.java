package com.ShineYamamoto.LessonManagerApp.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.ShineYamamoto.LessonManagerApp.user.dto.UserDetailDto;

@SpringBootTest(properties = {
		"spring.sql.init.mode=always",
		"spring.sql.init.schema-locationsclasspath:schema.sql",
		"spring.sql.init.data-locations=optional:classpath:/security-test-no-data.sql",
		"spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = Replace.ANY)
@Transactional
public class SecurityIntegrationTest {

	private static final long SELF_ID = 101L;
	private static final long OTHER_ID = 102L;
	
	private static final String PASSWORD = "TestPassword123!";
	private static final String SELF_PHONE = "+819012345678";
	
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private JdbcTemplate jdbc;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@BeforeEach
	void setUp() {
		// 外部キーで参照している側から削除する
		jdbc.update("DELETE FROM reservations");
		jdbc.update("DELETE FROM users");
		jdbc.update("DELETE FROM goal_levels");
		
		jdbc.update("""
				INSERT INTO goal_levels
					(id, level_code, display_order, enabled)
				VALUES (1, 'N1', 1, TRUE)
				""");
		
		jdbc.update("""
				MERGE INTO reservation_lock (lock_id)
				KEY (lock_id)
				VALUES (1)
				""");
		
		insertUser(SELF_ID, SELF_PHONE, "本人");
		insertUser(OTHER_ID, "+8190987654321", "他人");
	}
	
	@Test
	void 未ログインでは詳細画面を開けない() throws Exception {
		mockMvc.perform(get("/user/detail"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrlPattern("**/login"))
			.andExpect(unauthenticated());
	}
	
	@ParameterizedTest
	@ValueSource(strings = {
			"/admin/user/list",
			"/admin/user/detail/102"
	})
	void GENERALは管理画面を開けない(String url) throws Exception {
		mockMvc.perform(get(url)
				.with(user(loginUser("ROLE_GENERAL"))))
			.andExpect(status().isForbidden());
	}
	
	@Test
	void ADMINは管理画面を開ける() throws Exception {
		mockMvc.perform(get("/admin/user/list")
				.with(user(loginUser("ROLE_ADMIN"))))
			.andExpect(status().isOk())
			.andExpect(view().name("admin/user/list"));
	}
	
	@Test
	void 他人のIDを送っても本人の詳細が表示される() throws Exception {
		MvcResult result = mockMvc.perform(get("/user/detail")
				.with(user(loginUser("ROLE_GENERAL")))
				.param("userId", String.valueOf(OTHER_ID)))
			.andExpect(status().isOk())
			.andExpect(view().name("user/detail"))
			.andReturn();
		
		assertNotNull(result.getModelAndView());
		
		UserDetailDto dto = (UserDetailDto)
				result.getModelAndView()
					.getModel()
					.get("userDetailDto");
		
		assertNotNull(dto);
		assertEquals("本人", dto.getUserName());
		assertEquals(SELF_PHONE, dto.getE164PhoneNumber());
	}
	
	@Test
	void 他人のIDを送っても本人のユーザー名だけ更新される() throws Exception {
		String selfPasswordBefore = passwordOf(SELF_ID);
		String otherPasswordBefore = passwordOf(OTHER_ID);
		
		mockMvc.perform(post("/user/edit/name")
				.with(user(loginUser("ROLE_GENERAL")))
				.with(csrf())
				.param("userId", String.valueOf(OTHER_ID))
				.param("userName", "変更後の本人"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/user/detail"));
		
		// 本人の情報が更新された
		assertEquals("変更後の本人", nameOf(SELF_ID));
		assertEquals(selfPasswordBefore, passwordOf(SELF_ID));
		
		// 他人の情報は更新されない
		assertEquals("他人", nameOf(OTHER_ID));
		assertEquals(otherPasswordBefore, passwordOf(OTHER_ID));
	}
	
	@ParameterizedTest
	@ValueSource(strings = {
			"/user/edit/name",
			"/user/edit/phone",
			"/user/edit/password",
			"/user/edit/goal-level"
	})
	void CSRFトークン無しでは更新できない(String url) throws Exception {
		
		mockMvc.perform(post(url)
				.with(user(loginUser("ROLE_GENERAL"))))
			.andExpect(status().isForbidden());
	}
	
	@Test
	void 不正なSCRFトークンでは更新できない() throws Exception {
		String passwordBefore = passwordOf(SELF_ID);
		
		mockMvc.perform(post("/user/detail")
				.with(user(loginUser("ROLE_GENERAL")))
				.with(csrf().useInvalidToken())
				.param("update", "")
				.param("userName", "不正な変更")
				.param("password", "NewPassword123!"))
			.andExpect(status().isForbidden());
		
		assertEquals("本人", nameOf(SELF_ID));
		assertEquals(passwordBefore, passwordOf(SELF_ID));
	}
	
	@Test
	void 正しい情報でログインでき次のリクエストでも承認が維持される() throws Exception {
		
		MvcResult result = mockMvc.perform(post("/login")
				.with(csrf())
				.param("regionCode", "JP")
				.param("phoneNumber", "09012345678")
				.param("password", PASSWORD))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/home"))
			.andExpect(authenticated().withUsername(SELF_PHONE))
			.andReturn();
				
		MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
		
		assertNotNull(session);
		
		// ここでは.with(user(...))を付けない
		// ログイン時に保存されたセッションだけで認証できるか確認する
		mockMvc.perform(get("/user/detail").session(session))
			.andExpect(status().isOk())
			.andExpect(view().name("user/detail"))
			.andExpect(authenticated().withUsername(SELF_PHONE));
	}
	
	@Test
	void パスワードが違う場合はログインできない() throws Exception {
		mockMvc.perform(post("/login")
				.with(csrf())
				.param("regionCode", "JP")
				.param("phoneNumber", "09012345678")
				.param("password", "WrongPassword"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?error"))
			.andExpect(unauthenticated());
	}
	
	@Test
	void 不正な電話番号はエラー画面ではなくログイン画面へ戻る() throws Exception {
		mockMvc.perform(post("/login")
				.with(csrf())
				.param("regionCode", "JP")
				.param("phoneNumber", "07000000000")
				.param("password", PASSWORD))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?error"))
			.andExpect(unauthenticated());
	}
	
	@Test
	void セッションがなくなってもrememberMeCookieで承認できる() throws Exception {
		
		MvcResult loginResult = loginWithRememberMe();
		
		var rememberMeCookie = loginResult.getResponse().getCookie("remember-me");
		
		assertNotNull(rememberMeCookie);
		assertTrue(rememberMeCookie.getMaxAge() > 0); //Cookieの MaxAge = 0 は、ブラウザへ削除を指示していることを表す。
		
		// sessionを渡さず、cookieだけでアクセスする
		mockMvc.perform(get("/user/detail")
				.cookie(rememberMeCookie))
			.andExpect(status().isOk())
			.andExpect(view().name("user/detail"))
			.andExpect(authenticated().withUsername(SELF_PHONE));
	}
	
	@Test
	void ログアウトするとセッションとrememberMeCookieが終了する() throws Exception {
		
		MvcResult loginResult = loginWithRememberMe();
		
		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		
		var rememberMeCookie = loginResult.getResponse().getCookie("remember-me");
		
		assertNotNull(session);
		assertNotNull(rememberMeCookie);
		
		mockMvc.perform(post("/logout")
				.session(session)
				.cookie(rememberMeCookie)
				.with(csrf()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?logout"))
			.andExpect(cookie().maxAge("remember-me", 0))
			.andExpect(unauthenticated());
		
		assertTrue(session.isInvalid());
	}
	
	@Test
	void 他人のIDを送っても本人だけ削除されログアウトする() throws Exception {
		
		MvcResult loginResult = loginWithRememberMe();
		
		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		
		var rememberMeCookie = loginResult.getResponse().getCookie("remember-me");
		
		assertNotNull(session);
		assertNotNull(rememberMeCookie);
		
		mockMvc.perform(post("/user/detail")
				.session(session)
				.cookie(rememberMeCookie)
				.with(csrf())
				.param("delete", "")
				.param("userId", String.valueOf(OTHER_ID)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/user/signup"))
			.andExpect(cookie().maxAge("remember-me", 0))
			.andExpect(unauthenticated());
	}
	
	@Test
	void 予約POSTはCSRFトークンがなければ拒否される() throws Exception {
		
		mockMvc.perform(
				post("/user/reservation/single")
					.with(user(loginUser("ROLE_GENERAL")))
					.param(
							"reservationList[0].startsAt",
							"2030-01-15T10:00:00"))
				.andExpect(status().isForbidden());
	}
	
	@Test
	void 他人のIDを送っても本人のパスワードだけ変更される() throws Exception {
		
		String otherPasswordBefore = passwordOf(OTHER_ID);
		
		String newPassword = "NewPassword123456!";
		
		mockMvc.perform(post("/user/edit/password")
				.with(user(loginUser("ROLE_GENERAL")))
				.with(csrf())
				.param("userId", String.valueOf(OTHER_ID))
				.param("currentPassword", PASSWORD)
				.param("newPassword", newPassword)
				.param("confirmPassword", newPassword))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?passwordChanged"))
			.andExpect(unauthenticated());
		
		// 本人のパスワードが変更されている
		assertTrue(passwordEncoder.matches(newPassword, passwordOf(SELF_ID)));
		
		// 古いパスワードは使用できない
		assertFalse(passwordEncoder.matches(PASSWORD, passwordOf(SELF_ID)));
		
		// 他人のパスワードは変更されていない
		assertEquals(
				otherPasswordBefore,
				passwordOf(OTHER_ID));
	}
	
	@Test
	void 無効化された目標レベルには変更できない() throws Exception {
		
		// 無効化された目標レベルを登録
		jdbc.update("""
				INSERT INTO goal_levels
					(id, level_code, display_order, enabled)
				VALUES
					(2, 'N2', 2, FALSE)
				""");
		
		Integer before = goalLevelOf(SELF_ID);
		
		mockMvc.perform(post("/user/edit/goal-level")
				.with(user(loginUser("ROLE_GENERAL")))
				.with(csrf())
				.param("goalLevelId", "2"))
			.andExpect(status().isOk())
			.andExpect(view().name("user/edit/goal-level"))
			.andExpect(model().attributeHasFieldErrors(
					"userGoalLevelEditForm",
					"goalLevelId"));
		
		// 目標レベルが変更されていない
		assertEquals(before, goalLevelOf(SELF_ID));
	}
	
	@Test
	void アカウント削除時に本人の予約情報のみ削除される() throws Exception {
		
		// 本人の予約を登録
		jdbc.update("""
				INSERT INTO reservations
					(user_id, starts_at, ends_at)
				VALUES
					(?, '2030-01-15 10:00:00', '2030-01-15 11:00:00')
				""", SELF_ID);
		
		// 他人の予約を登録
		jdbc.update("""
				INSERT INTO reservations
					(user_id, starts_at, ends_at)
				VALUES
					(?, '2030-01-15 11:00:00', '2030-01-15 12:00:00')
				""", OTHER_ID);
		
		// アカウント削除
		mockMvc.perform(post("/user/detail")
				.with(user(loginUser("ROLE_GENERAL")))
				.with(csrf())
				.param("delete", "true")
				.param("deleteReservations", "true")
				.param("userId", String.valueOf(OTHER_ID)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/user/signup"));
		
		// 本人のアカウントが削除されている
		assertEquals(0, jdbc.queryForObject(
				"SELECT COUNT(*) FROM users WHERE user_id = ?",
				Integer.class,
				SELF_ID));
		
		// 本人の予約が削除されている
		assertEquals(0, jdbc.queryForObject(
				"SELECT COUNT(*) FROM reservations WHERE user_id = ?",
				Integer.class,
				SELF_ID));
		
		// 他人のアカウントが残っている
		assertEquals(1, jdbc.queryForObject(
				"SELECT COUNT(*) FROM users WHERE user_id = ?",
				Integer.class,
				OTHER_ID));
		
		// 他人の予約が残っている
		assertEquals(1, jdbc.queryForObject(
				"SELECT COUNT(*) FROM reservations WHERE user_id = ?",
				Integer.class,
				OTHER_ID));
	}
	
	// ---------- テスト準備用の共通処理 ----------
	
	private void insertUser(long id, String phone, String name) {
		jdbc.update("""
				INSERT INTO users
					(user_id, e164_phone_number, user_name, password, goal_level_id, role)
				VALUES (?, ?, ?, ?, 1, 'ROLE_GENERAL')
				""",
				id, phone, name, passwordEncoder.encode(PASSWORD));
	}
	
	private LoginUser loginUser(String authority) {
		return new LoginUser(
			SELF_ID,
			SELF_PHONE,
			"unused",
			List.of(new SimpleGrantedAuthority(authority)),
			"本人"
		);
	}
	
	private String nameOf(long userId) {
		return jdbc.queryForObject(
				"SELECT user_name FROM users WHERE user_id = ?",
				String.class,
				userId
		);
	}
	
	private String passwordOf(long userId) {
		return jdbc.queryForObject(
				"SELECT password FROM users WHERE user_id = ?",
				String.class,
				userId
		);
	}
	
	private Integer goalLevelOf(long userId) {
		return jdbc.queryForObject(
				"SELECT goal_level_id FROM users WHERE user_id = ?",
				Integer.class,
				userId);
	}
	
	private MvcResult loginWithRememberMe() throws Exception {
		return mockMvc.perform(post("/login")
				.with(csrf())
				.param("regionCode", "JP")
				.param("phoneNumber", "09012345678")
				.param("password", PASSWORD)
				.param("remember-me", "on"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/home"))
			.andExpect(authenticated())
			.andExpect(cookie().exists("remember-me"))
			.andReturn();
	}
}
