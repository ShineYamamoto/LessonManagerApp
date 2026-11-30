package com.ShineYamamoto.LessonManagerApp.user.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ShineYamamoto.LessonManagerApp.goallevel.domain.model.GoalLevel;
import com.ShineYamamoto.LessonManagerApp.goallevel.domain.service.GoalLevelService;
import com.ShineYamamoto.LessonManagerApp.security.LoginUser;
import com.ShineYamamoto.LessonManagerApp.user.domain.model.User;
import com.ShineYamamoto.LessonManagerApp.user.domain.service.UserService;
import com.ShineYamamoto.LessonManagerApp.user.form.UserGoalLevelEditForm;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user/edit/goal-level")
@RequiredArgsConstructor
public class UserGoalLevelEditController {

	private final UserService userService;
	private final GoalLevelService goalLevelService;
	private final MessageSource messageSource;
	
	@ModelAttribute("goalLevels")
	public List<GoalLevel> goalLevels() {
		return goalLevelService.getSelectableGoalLevels();
	}
	
	/** 目標レベル編集画面を表示 */
	@GetMapping
	public String getEdit(
			@AuthenticationPrincipal LoginUser loginUser,
			Model model) {
		
		// 現在のユーザー情報を取得
		User user = userService.getUserById(loginUser.getUserId());
		
		if (user == null) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,
					"ユーザーが存在しません。");
		}
		
		// Formを生成
		UserGoalLevelEditForm form = new UserGoalLevelEditForm();
		
		//現在の目標レベルを設定
		if (goalLevelService.isSelectable(user.getGoalLevelId())) {
			form.setGoalLevelId(user.getGoalLevelId());
		}
		
		// Modelに登録
		model.addAttribute(
				"userGoalLevelEditForm",
				form);
		
		return "user/edit/goal-level";
	}
	
	/** 目標レベル更新処理 */
	@PostMapping
	public String postEdit(
			@AuthenticationPrincipal LoginUser loginUser,
			@ModelAttribute("userGoalLevelEditForm") @Validated UserGoalLevelEditForm form,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes,
			Locale locale) {
		
		// 入力チェック
		if (bindingResult.hasErrors()) {
			return "user/edit/goal-level";
		}
		
		// 目標レベル更新
		boolean updated = userService.updateGoalLevel(
				loginUser.getUserId(),
				form.getGoalLevelId());
		
		// 更新結果を確認
		if (!updated) {
			bindingResult.rejectValue(
					"goalLevelId",
					"user.goal.edit.error.update");
			
		return "user/edit/goal-level";
		}
		
		// 完了メッセージを取得
		String successMessage = messageSource.getMessage(
				"user.goal.edit.success",
				null,
				locale);
		
		// リダイレクト先へメッセージを渡す
		redirectAttributes.addFlashAttribute(
				"successMessage",
				successMessage);
		
		return "redirect:/user/detail";
	}
}
