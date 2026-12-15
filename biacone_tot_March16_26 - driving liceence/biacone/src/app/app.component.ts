import { Component, HostListener, OnInit } from '@angular/core';
import { Router, ActivatedRoute, Event, RoutesRecognized } from '@angular/router';
import { Location } from '@angular/common';
import { PrivilegesService } from './privileges.service';
import { Menu } from './admin/models/menu.model';
import { AuthService } from './auth.service';
import { Employee } from './admin/models/employee.model';
import { BnNgIdleService } from 'bn-ng-idle';

// import { WindowService } from './window.service';


@Component({
    selector: 'app-root',
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {


    title = 'Brandix';
    url = '';
    menu: Array<Menu> = [];
    roleId: number;
    username = '';
    todayDate: Date = new Date();
    time = new Date();
    timer; pagePath = "";
    constructor(private location: Location, private router: Router, private privilegesService: PrivilegesService,
        private authService: AuthService, private bnIdle: BnNgIdleService) {
        //method with 300 seconds (5 minutes) 
        this.bnIdle.startWatching(300).subscribe((res) => {
            if (res) {
                if (location.path() !== "/screener" && location.path() !== "/main-scanner") {
                    console.log("session expired");
                    this.logout();
                }
            }
        })

        router.events.subscribe((event: Event) => {
            if (event instanceof RoutesRecognized) {
                if (location.path() !== '' && location.path() !== "/resetPassword") {
                    if (!authService.isUserExist()) {
                        router.navigate(['login']);
                    }
                }
            }
        });
        if (location.path() !== '' && location.path() !== "/resetPassword") {
            if (!authService.isUserExist()) {
                router.navigate(['login']);
            }
        }
        this.pagePath = (location.path() == '/screener' || location.path() == '/main-scanner') ? 'screener' : location.path();
    }




    ngOnInit() {
        this.authService.roleIdObservable.subscribe((roleId: number) => {

            this.roleId = roleId;
            this.getDynamicMenu();
            var middleName = this.authService.getUser().middleName != null && this.authService.getUser().middleName != "" ? " " + this.authService.getUser().middleName : "";
            this.username = this.authService.getUser().firstName + middleName + " " + this.authService.getUser().lastName;
        });

        if (this.authService.isUserExist()) {
            this.roleId = this.authService.getUser().roleId;
            this.getDynamicMenu();
            var middleName = this.authService.getUser().middleName != null && this.authService.getUser().middleName != "" ? " " + this.authService.getUser().middleName : "";
            this.username = this.authService.getUser().firstName + middleName + " " + this.authService.getUser().lastName;
            if (this.location.path() == '' || this.location.path() == '/login') {
                this.router.navigate(['welcome']);
            }

        }
        this.timer = setInterval(() => {
            this.time = new Date();
        }, 1000);

        this.authService.screenerScreenObservable.subscribe((flag: boolean) => {
            if (flag) {
                this.pagePath = "welcome";
            }
        });
    }
    ngOnDestroy() {
        clearInterval(this.timer);
    }
    isUserLoggedIn() {
        return this.authService.checkLoginStatus();
    }

    getDynamicMenu() {
        console.log('Role Id::::', this.roleId); this.menu = [];
        this.privilegesService.getDynamicMenu(this.roleId).subscribe((result: Array<Menu>) => {
            console.log(result);
            result.forEach(item => {
                if (item.menuId != 35 && item.menuId != 36 && item.menuId != 37) {
                    this.menu.push(item);
                }
            });
            console.log(this.menu);
            //   this.menu = result;
        });
    }

    logout() {
        // //event.preventyDefault(); 
        // sessionStorage.setItem('user',null);
        // //sessionStorage.setItem("Loginstatus","0");
        // this.isUserLoggedIn();
        // //sessionStorage.clear();
        // //this.authService.logout().subscribe()
        // //alert('User logged out successfully...! ');
        // //window.location.href = 'login';
        // //this.authService.behaviour.next("logout");
        // this.router.navigate(['login']);
        this.authService.logout();
        //alert('User logged out successfully...! ');
        // alert(window.location.protocol+"//"+window.location.hostname);
        var currentpath = window.location.href.split('/#/');
        window.location.href = currentpath[0];

        sessionStorage.clear();
    }
    Logoicon(menuname: string) {
        if (menuname.toLocaleLowerCase() == "vehicle") {
            return "fa fa-bus";
        } else {
            return "icon-user";
        }
    }
    GotoScreener() {
        this.pagePath = "screener";
    }

    @HostListener('window:popstate', ['$event'])
    onPopState(event) {
        if (this.pagePath == "screener" && this.location.path() == "/welcome") {
            this.pagePath = "welcome";
        } else if (this.location.path() == "/main-scanner" || this.location.path() == "/screener") {
            this.pagePath = "screener";
        }
    }

}

