package com.biac.vms.visitorenum;

public enum VisitorEnum {

	REGISTERED("0"),
	IN("1"),
	OUT("2"),
	ACTIVE("3"),
	INACTIVE("4"),
	BLOCK("5");

	private String name;
	
	VisitorEnum(String name) {
		this.setName(name);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
}
