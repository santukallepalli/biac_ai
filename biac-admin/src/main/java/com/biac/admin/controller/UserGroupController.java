package com.biac.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.admin.entity.UserGroup;
import com.biac.admin.service.UserGroupService;

@RestController
@RequestMapping("api/userGroup")
public class UserGroupController {
	
	@Autowired
	private UserGroupService userGroupService;
	
	@PostMapping("")
	public  UserGroup saveUserGroup(@RequestBody UserGroup userGroup) {
		return userGroupService.saveUserGroup(userGroup);
	}

}
