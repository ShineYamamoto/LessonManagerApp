package com.ShineYamamoto.LessonManagerApp.user.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Pageable;

import com.ShineYamamoto.LessonManagerApp.user.domain.model.User;

@Mapper
public interface UserMapper {
	
	/** ユーザー登録 */
	public int insertOne(User user);
	
	/** ユーザー件数取得 */
	public int count(User user);
	
	/** ユーザー取得（複数） */
	public List<User> findMany(
			@Param("user") User user,
			@Param("pageable") Pageable pageable);
	
	/** ユーザーIDから1件取得 */
	public User findById(Long userId);
	
	/** E164PhoneNumberから1件取得 */
	public User findByE164PhoneNumber(String e164PhoneNumber);
	
	/** ユーザー名更新 */
	int updateUserName(
			@Param("userId") Long userId,
			@Param("userName") String userName);
	
	/** ユーザー電話番号更新 */
	int updatePhoneNumber(
			@Param("userId") Long userId,
			@Param("oldPhoneNumber") String oldPhoneNumber,
			@Param("newPhoneNumber") String newPhoneNumber,
			@Param("expectedPasswordHash") String expectedPasswordHash);
	
	/** ユーザーパスワード更新 */
	int updatePassword(
			@Param("userId") Long userId,
			@Param("e164PhoneNumber") String e164PhoneNumber,
			@Param("newPasswordHash") String newPasswordHash,
			@Param("expectedPasswordHash") String expectedPasswordHash);
	
	/** ユーザー目標レベル更新 */
	int updateGoalLevel(
			@Param("userId") Long userId,
			@Param("goalLevelId") Integer goalLevelId);
	
	/** ユーザー更新(1件) */
	public int updateById(
			@Param("userId") Long userId,
			@Param("password") String password,
			@Param("userName")  String userName);
	
	/** ユーザー削除（1件） */
	public int deleteById(Long userId);
	
	/** ユーザーの授業時間を取得する */
	Integer findLessonMinutesByUserId(
			@Param("userId") Long userId);
}
