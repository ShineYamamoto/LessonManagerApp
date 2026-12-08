package com.ShineYamamoto.LessonManagerApp.user.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.ShineYamamoto.LessonManagerApp.security.LoginUser;
import com.ShineYamamoto.LessonManagerApp.user.domain.model.User;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService.AccountDeleteResult;
import com.ShineYamamoto.LessonManagerApp.user.dto.UserDetailDto;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserDetailController {

	private final UserService userService;
	
	private final ModelMapper modelMapper;
	
	/** ユーザー詳細画面を表示 */
	@GetMapping("/detail")
	public String getUserDetail(
			@AuthenticationPrincipal LoginUser loginUser,
			Model model) {
		
		// ユーザー1件取得
		User user = userService.getUserById(loginUser.getUserId());
		if (user == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ユーザーが存在しません");
		}
		
		// UserをDtoに変換
		UserDetailDto dto = modelMapper.map(user, UserDetailDto.class);
		
		// 予約情報の有無を確認
		boolean hasReservations = user.getReservationList() != null && !user.getReservationList().isEmpty();
		
		// Modelに登録
		model.addAttribute("userDetailDto", dto);
		model.addAttribute("hasReservations", hasReservations);
		
		// ユーザー詳細画面を表示
		return "user/detail";
	}
	
	/** ユーザー削除処理し、ログアウトする
	 * deleteReserevation: ユーザーが予約情報を一括削除することを了承したか判定する値 */
	@PostMapping(value = "/detail", params = "delete")
	public String deleteUser(
			@AuthenticationPrincipal LoginUser loginUser,
			@RequestParam(name = "deleteReservations", defaultValue = "false") boolean deleteReservations,
			HttpServletRequest request) throws ServletException {
		
		AccountDeleteResult result;
		
		try {
			// ユーザーを削除
			result = userService.deleteUserById(loginUser.getUserId(), deleteReservations);
			
		} catch (DataIntegrityViolationException e) {
			
			// 関連データ制約によって削除できなかった場合
			return "redirect:/user/detail?deleteError";
		}

		// 予約情報の削除について確認が必要な場合
		if (result == AccountDeleteResult.CONFIRM_REQUIRED) {
			
			return "redirect:/user/detail?confirmDelete";
		}
		
		// セッション・認証情報・remember-meを終了
		request.logout();
		
		// 既にアカウントが存在しない場合
		if (result == AccountDeleteResult.NOT_FOUND) {
			
			return "redirect:/login?reauth";
		}
		
		// サインアップ画面にリダイレクト
		return "redirect:/user/signup";
	}
}
