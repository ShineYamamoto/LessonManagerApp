package com.ShineYamamoto.LessonManagerApp.user.form;

import jakarta.validation.constraints.NotNull;

import com.ShineYamamoto.LessonManagerApp.user.validation.GoalCheck;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserGoalLevelEditForm {

	@NotNull
	@GoalCheck
	private Integer goalLevelId;
}
