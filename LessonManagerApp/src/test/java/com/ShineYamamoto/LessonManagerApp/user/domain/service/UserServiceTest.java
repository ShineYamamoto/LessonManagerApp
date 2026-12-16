package com.ShineYamamoto.LessonManagerApp.user.domain.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ShineYamamoto.LessonManagerApp.common.service.PhoneNumberService;
import com.ShineYamamoto.LessonManagerApp.reservation.repository.ReservationLockMapper;
import com.ShineYamamoto.LessonManagerApp.reservation.repository.ReservationMapper;
import com.ShineYamamoto.LessonManagerApp.user.domain.model.User;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService.AccountDeleteResult;
import com.ShineYamamoto.LessonManagerApp.user.repository.UserMapper;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	private UserMapper mapper;
	private PhoneNumberService phoneNumberService;
	private UserService userService;
	private PasswordEncoder encoder;
	private ReservationMapper reservationMapper;
	private ReservationLockMapper reservationLockMapper;
	
	// テスト対象の生成は@BeforeEachにまとめる
	@BeforeEach
	void setUp() {
		mapper = mock(UserMapper.class);
		phoneNumberService = mock(PhoneNumberService.class);
		encoder = mock(PasswordEncoder.class);
		
		reservationMapper = mock(ReservationMapper.class);
		reservationLockMapper = mock(ReservationLockMapper.class);
		
		userService = new UserService(
				mapper,
				phoneNumberService,
				encoder,
				reservationMapper,
				reservationLockMapper);
	}
	
	
	@Test
	void signupで電話番号をE164形式に変換して登録する() {
		
		// 準備
		User user = new User();
		
		String rawPassword = "pass";
		String expectedHashPassword = "encoder-password";
		user.setPassword(rawPassword);
		
		String regionCode = "JP";
		String rawPhoneNumber = "09012345678";
		String expectedE164PhoneNumber = "+819012345678";
		
		// ハッシュ化処理の戻り値を設定する
		when(encoder.encode(rawPassword))
			.thenReturn(expectedHashPassword);
		
		when(mapper.insertOne(user)).thenReturn(1);
		
		when(phoneNumberService.toE164(
				regionCode, 
				rawPhoneNumber
		)).thenReturn(expectedE164PhoneNumber);
		
		// 実行
		userService.signup(user, regionCode, rawPhoneNumber);
		
		// 確認
		assertEquals("ROLE_GENERAL", user.getRole());
		assertEquals("+819012345678", user.getE164PhoneNumber());
		assertEquals(expectedHashPassword, user.getPassword());
		
		//signup()を実行したとき、toE164メソッドが1回呼び出されたことを確認
		verify(phoneNumberService).toE164(
				regionCode,
				rawPhoneNumber
		);
		// signup()を実行したとき、Mapperの登録処理が1回呼び出されたことを確認
		verify(mapper).insertOne(user);
		
		// signup()を実行したとき、encode処理が1回呼び出されたことを確認
		verify(encoder).encode(rawPassword);
	}
	
	@Test
	void 電話番号を正常に変更できる() {
		
		Long userId = 1L;
		
		String oldPhone = "+819012345678";
		String newPhone = "+819087654321";
		
		User user = new User();
		
		user.setUserId(userId);
		user.setE164PhoneNumber(oldPhone);
		user.setPassword("hashedPassword");
		
		when(mapper.findByE164PhoneNumber(oldPhone))
				.thenReturn(user);
		
		when(encoder.matches("password", "hashedPassword"))
				.thenReturn(true);
		
		when(phoneNumberService.toE164("JP", "09087654321"))
				.thenReturn(newPhone);
		
		when(mapper.updatePhoneNumber(userId, oldPhone, newPhone, "hashedPassword"))
				.thenReturn(1);
		
		UserService.PhoneUpdateResult result = userService.updatePhoneNumber(userId, oldPhone, "JP", "09087654321", "password");
		
		assertEquals(
				UserService.PhoneUpdateResult.SUCCESS,
				result);
		
		verify(mapper).updatePhoneNumber(userId, oldPhone, newPhone, "hashedPassword");
	}
	
	@Test
	void パスワードが異なる場合は電話番号を更新しない() {
		
		Long userId = 1L;
		String oldPhone ="+819012345678";
		
		User user = new User();
		
		user.setUserId(userId);
		user.setE164PhoneNumber(oldPhone);
		user.setPassword("hashedPassword");
		
		when(mapper.findByE164PhoneNumber(oldPhone))
				.thenReturn(user);
		
		when(encoder.matches("wrongPassword", "hashedPassword"))
				.thenReturn(false);
		
		when(phoneNumberService.toE164("JP", "09087654321"))
				.thenReturn("+819087654321");
		
		UserService.PhoneUpdateResult result = userService.updatePhoneNumber(userId, oldPhone, "JP", "09087654321", "wrongPassword");
		
		assertEquals(
				UserService.PhoneUpdateResult.INVALID_PASSWORD,
				result);
		
		verify(mapper, never()).updatePhoneNumber(anyLong(), anyString(), anyString(), anyString());
	}
	
	@Test
	void パスワードを正常に変更できる() {
		
		Long userId = 1L;
		
		String phoneNumber ="+819012345678";
		String currentPassword = "OldPassword123!";
		String newPassword = "NewPassword123456!";
		
		User user = new User();
		
		user.setUserId(userId);
		user.setE164PhoneNumber(phoneNumber);
		user.setPassword("oldHash");
		
		when(mapper.findByE164PhoneNumber(phoneNumber))
				.thenReturn(user);
		
		when(encoder.matches(currentPassword, "oldHash"))
				.thenReturn(true);
		
		when(encoder.matches(newPassword, "oldHash"))
				.thenReturn(false);
		
		when(encoder.encode(newPassword))
				.thenReturn("newHash");
		
		when(mapper.updatePassword(userId, phoneNumber, "newHash", "oldHash"))
				.thenReturn(1);
		
		UserService.PasswordUpdateResult result = userService.updatePassword(
				userId,
				phoneNumber,
				currentPassword,
				newPassword);
		
		assertEquals(
				UserService.PasswordUpdateResult.SUCCESS,
				result);
		
		verify(mapper).updatePassword(userId, phoneNumber, "newHash", "oldHash");
	}
	
	@Test
	void 現在のパスワードが違う場合はパスワードを更新できない() {
		
		Long userId = 1L;
		String phoneNumber = "+819012345678";
		
		User user = new User();
		
		user.setUserId(userId);
		user.setPassword("oldHash");
		
		when(mapper.findByE164PhoneNumber(phoneNumber))
				.thenReturn(user);
		
		when(encoder.matches("wrongPassword", "oldHash"))
				.thenReturn(false);
		
		UserService.PasswordUpdateResult result = userService.updatePassword(
				userId,
				phoneNumber,
				"wrongPassword",
				"newPassword123456!");
		
		assertEquals(
				UserService.PasswordUpdateResult.INVALID_CURRENT_PASSWORD,
				result);
		
		verify(encoder, never()).encode(anyString());
		
		verify(mapper, never()).updatePassword(
				anyLong(),
				anyString(),
				anyString(),
				anyString());
	}
	
	@Test
	void 予約情報が存在し削除許可未確認の場合は削除しない() {
		
		Long userId = 1L;
		
		when(reservationLockMapper.lock())
				.thenReturn(1);
		
		when(reservationMapper.countUpcomingByUserId(
				eq(userId),
				any(LocalDateTime.class)))
				.thenReturn(2);
		
		AccountDeleteResult result = userService.deleteUserById(userId, false);
		
		assertEquals(
				AccountDeleteResult.CONFIRM_REQUIRED,
				result);
		
		verify(reservationMapper, never()).deleteByUserId(anyLong());
		
		verify(mapper, never()).deleteById(anyLong());
	}
	
	@Test
	void 予約情報を削除してからユーザーを削除する() {
		
		Long userId = 1L;
		
		when(reservationLockMapper.lock())
				.thenReturn(1);
		
		when(reservationMapper.deleteByUserId(userId))
				.thenReturn(2);
		
		when(mapper.deleteById(userId))
				.thenReturn(1);
		
		AccountDeleteResult result = userService.deleteUserById(userId, true);
		
		assertEquals(
				AccountDeleteResult.SUCCESS,
				result);
	}
}