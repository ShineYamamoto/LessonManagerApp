package com.ShineYamamoto.LessonManagerApp.user.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ShineYamamoto.LessonManagerApp.security.LoginUser;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService.PasswordUpdateResult;
import com.ShineYamamoto.LessonManagerApp.user.form.UserPasswordEditForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user/edit/password")
@RequiredArgsConstructor
public class UserPasswordEditController {

	private final UserService userService;
	
	/** パスワード変種画面を表示 */
	@GetMapping
	public String getEdit(
			@ModelAttribute("userPasswordEditForm") UserPasswordEditForm form) {
		
		return "user/edit/password";
	}
	
	/** パスワード更新処理 */
	@PostMapping
	public String postEdit(
			@AuthenticationPrincipal LoginUser loginUser,
			@ModelAttribute("userPasswordEditForm") @Validated UserPasswordEditForm form,
			BindingResult bindingResult,
			HttpServletRequest request) throws ServletException {
		
		// 入力チェック
		if (bindingResult.hasErrors()) {
			return "user/edit/password";
		}
		
		// 確認用パスワードとの一致確認
		if (!form.getNewPassword().equals(form.getConfirmPassword())) {
			bindingResult.rejectValue(
					"confirmPassword",
					"user.password.edit.error.mismatch");
			
			return "user/edit/password";
		}
		
		// パスワード更新処理
		PasswordUpdateResult result = userService.updatePassword(
				loginUser.getUserId(),
				loginUser.getUsername(),
				form.getCurrentPassword(),
				form.getNewPassword());
		
		// 更新結果に応じて処理を分岐
		switch (result) {
		
			case INVALID_CURRENT_PASSWORD ->
				bindingResult.rejectValue(
						"currentPassword",
						"user.password.edit.error.current");
				
			case INVALID_NEW_PASSWORD ->
				bindingResult.rejectValue(
						"newPassword",
						"user.password.edit.error.invalid");
				
			case SAME_PASSWORD ->
				bindingResult.rejectValue(
						"newPassword",
						"user.password.edit.error.same");
				
			case STALE_LOGIN -> {
				request.logout();
				return "redirect:/login?reauth";
			}
			
			case SUCCESS -> {
				request.logout();
				return "redirect:/login?passwordChanged";
			}
		}
		
		return "user/edit/password";
	}
}
