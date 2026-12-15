import { Module } from './module.model';

export class Menu {
    menuId: number;
	name: string;
	config1: string;
	config2: string;
    subMenu: Array<Menu> ;
}

