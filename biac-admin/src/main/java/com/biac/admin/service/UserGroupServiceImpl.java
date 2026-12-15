package com.biac.admin.service;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.admin.entity.Group;
import com.biac.admin.entity.User;
import com.biac.admin.entity.UserGroup;
import com.biac.admin.repository.GroupRepository;
import com.biac.admin.repository.UserGroupRepository;
import com.biac.admin.repository.UserRepository;

@Service
public class UserGroupServiceImpl implements UserGroupService {
	@Autowired
	private UserGroupRepository repository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private GroupRepository groupRepository;
	
	@Transactional
	public UserGroup saveUserGroup(UserGroup userGroup) {
		System.out.println(userGroup.getUser());
		
		// User user = userRepository.save(userGroup.getUser());
		 // Group group = groupRepository.save(userGroup.getGroup());
		
		// userGroup.setUser(user);
		// userGroup.setGroup(group);
		return repository.save(userGroup);
	}

}
