package com.ShineYamamoto.LessonManagerApp.reservation.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ReservationCancelForm {

	@NotNull
	@Min(0)
	private Long expectedVersion;
	
	// 予約IDはURLから取得する
}
