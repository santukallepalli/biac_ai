import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleStatusNotAvailableModel, VehicleEventsModel, RouteNoModel, VehicleEmployeeModel } from '../../models/mshiftwisevehiclestatusreport.model';
import { VehicleStatusService } from '../../services/vehiclestatus.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { Select2Data, Select2UpdateEvent } from 'ng-select2-component';
@Component({
  selector: 'app-vehiclestatusnotavailable',
  templateUrl: './vehiclestatusnotavailable.component.html',
  styleUrls: ['./vehiclestatusnotavailable.component.css']
})
export class VehiclestatusnotavailableComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vehiclestatusnotavailabelst: VehicleStatusNotAvailableModel[] = [];
  routenolst: RouteNoModel[] = []; VehicledeptID = 0;
  fromDate = ""; shift = "1"; entry = "1"; fromtime = "05:00"; totime = "11:00"; shiftval = "A"; entryval = "IN";
  dtTrigger: Subject<any> = new Subject(); closeResult: string; rdvehicleissue = "";
  showedit = false; vehicleAvailable = new VehicleStatusNotAvailableModel(); savebutton = false;
  timeval = ""; timereaseon = ""; routenoval = ""; routetime = ""; vehicleid = 0; routechangereason = "";
  buschangerdselect = ""; buschangerfidtime = ""; buschangerfidreason = ""; buschangerfidvehicleno = "";
  buschangenonrfidtime = ""; buschangenonrfidreason = ""; buschangenonrfidvehicleno = "";

  SelectRouteData: Select2Data[] = []; requiredmsg = false;
  SelectVehicleNoData: Select2Data[] = [];
  constructor(private router: Router, private route: ActivatedRoute, private statusServices: VehicleStatusService, private modalService: NgbModal, private messageService: MessageService) {
    this.route.queryParams.subscribe(params => {
      this.fromDate = params["fromdate"];
      this.fromtime = params["fromtime"];
      this.totime = params["totime"];
      this.entry = params["entry"];
      this.entryval = this.entry == "1" ? "IN" : "OUT";
      this.showedit = this.formatDate(new Date()) == this.fromDate ? true : false;
      this.retriveVehicleData();
    });
  }

  ngOnInit() {
    this.GetallRouteNo();
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        'print',
        {
          extend: 'pdf',
          title: 'Vehicle Status Not available',
          filename: 'vehiclestatusnotavailable',
          exportOptions: {
            columns: [0, 1, 2]
          }

        }, {
          extend: 'excel',
          title: 'Vehicle Status Not available',
          filename: 'vehiclestatusnotavailable',
          exportOptions: {
            columns: [0, 1, 2]
          }
        }]
    };
  }
  retriveVehicleData() {
    this.statusServices.getVehicleStatusNotAvailable(this.fromDate, this.fromtime, this.totime, Number(this.entry), 500).subscribe((notavailbledata: VehicleStatusNotAvailableModel[]) => {
      this.vehiclestatusnotavailabelst = notavailbledata;
      console.log(notavailbledata);
      this.rerender();
    });
  }
  GetallRouteNo() {
    this.statusServices.getAllRouteNo().subscribe((routnodata: RouteNoModel[]) => {
      var nolst = new Array(); var vehiclenolst = new Array();
      routnodata.forEach(item => {
        nolst.push({ value: item.id, label: item.routeNo });
        vehiclenolst.push({ value: item.id, label: item.vehicleNo });
      });
      this.SelectRouteData = nolst;
      this.SelectVehicleNoData = vehiclenolst;
    });
  }

  update1(event: Select2UpdateEvent<string>) {
    event.options.forEach(data => {
      this.routenoval = data.label;
    });
  }
  updatevehicele(event: Select2UpdateEvent<string>) {
    event.options.forEach(data => {
      this.buschangerfidvehicleno = String(data.value);
    });
  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    this.dtTrigger.unsubscribe();
  }
  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }
  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
    });
  }
  showEditModel(content, items: VehicleStatusNotAvailableModel) {
    this.vehicleAvailable = items;
    this.rdvehicleissue = ""; this.savebutton = false;
    this.timeval = ""; this.timereaseon = ""; this.routenoval = ""; this.routetime = ""; this.routechangereason = ""; this.requiredmsg = false;
    this.buschangerdselect = ""; this.buschangerfidtime = ""; this.buschangerfidreason = ""; this.buschangerfidvehicleno = "";
    this.buschangenonrfidtime = ""; this.buschangenonrfidreason = ""; this.buschangenonrfidvehicleno = "";
    this.vehicleid = items.vehicleID;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  };
  UpdateVehicle() {
    if (this.rdvehicleissue != "") {
      if ((this.rdvehicleissue == "timeissue" && this.timeval) || (this.rdvehicleissue == "routechange" && this.routenoval && this.routetime)) {
        const eventDta = new VehicleEventsModel(); this.savebutton = true; this.requiredmsg = false;
        if (this.rdvehicleissue == "timeissue") {
          eventDta.dtEventReal = this.formatDate(new Date()) + " " + this.timeval + ".00";
          eventDta.dtEventUpload = this.formatDate(new Date()) + " " + this.timeval + ".00";
          eventDta.remarks = this.timereaseon;
          eventDta.idEmpNum = this.vehicleid;
        } if (this.rdvehicleissue == "routechange") {
          eventDta.dtEventReal = this.formatDate(new Date()) + " " + this.routetime + ".00";
          eventDta.dtEventUpload = this.formatDate(new Date()) + " " + this.routetime + ".00";
          eventDta.remarks = this.routechangereason;
          eventDta.idEmpNum = this.vehicleid;
        }
        this.statusServices.saveVehicelEvent(eventDta).subscribe((result: any) => {
          this.timeval = ""; this.timereaseon = "";
          if (this.rdvehicleissue == "routechange") {
            this.statusServices.updateVehiclerouteChange(this.routenoval, this.vehicleid).subscribe((response: any) => {
              this.routenoval = ""; this.routetime = ""; this.routechangereason = "";
              this.savebutton = false; this.modalService.dismissAll();
              this.messageService.add({ severity: 'success', summary: 'Saved Successfully', detail: '', sticky: false });
              this.retriveVehicleData();
            });
          } else {
            this.savebutton = false; this.vehicleid = 0; this.modalService.dismissAll();
            this.messageService.add({ severity: 'success', summary: 'Saved Successfully', detail: '', sticky: false });
            this.retriveVehicleData();
          }
        });
      } else if (this.rdvehicleissue == "buschange") {
        this.BuschangeFun();
      }
      else {
        this.requiredmsg = true;
      }
    }
    else {
      this.messageService.add({ severity: 'error', summary: 'Please select issue', detail: '', sticky: false });
    }

  }
  public BuschangeFun() {
    if (this.buschangerdselect == "rfid" && this.buschangerfidvehicleno && this.buschangerfidtime && this.buschangerfidreason) {
      const eventDta = new VehicleEventsModel(); this.savebutton = true; this.requiredmsg = false;
      eventDta.dtEventReal = this.formatDate(new Date()) + " " + this.buschangerfidtime + ".00";
      eventDta.dtEventUpload = this.formatDate(new Date()) + " " + this.buschangerfidtime + ".00";
      eventDta.remarks = this.buschangerfidreason;
      eventDta.idEmpNum = Number(this.buschangerfidvehicleno);
      this.statusServices.saveVehicelEvent(eventDta).subscribe((result: any) => {
        this.savebutton = false; this.buschangerfidvehicleno = ""; this.buschangerfidtime = ""; this.buschangerfidreason = ""; this.modalService.dismissAll();
        this.messageService.add({ severity: 'success', summary: 'Saved Successfully', detail: '', sticky: false });
        this.retriveVehicleData();
      });
    } else if (this.buschangerdselect == "nonrfid" && this.buschangenonrfidvehicleno && this.buschangenonrfidtime && this.buschangenonrfidreason) {
      this.savebutton = true; this.requiredmsg = false;
      const EmpData = new VehicleEmployeeModel();
      EmpData.tFirstName = this.buschangenonrfidvehicleno;
      EmpData.tLastName = this.vehicleAvailable.routeNo;
      EmpData.idDepartment = this.vehicleAvailable.deptID;
      this.statusServices.saveVehicelEmployee(EmpData).subscribe((result: any) => {
        const eventDta = new VehicleEventsModel();
        eventDta.dtEventReal = this.formatDate(new Date()) + " " + this.buschangenonrfidtime + ".00";
        eventDta.dtEventUpload = this.formatDate(new Date()) + " " + this.buschangenonrfidtime + ".00";
        eventDta.remarks = this.buschangenonrfidreason;
        eventDta.idEmpNum = Number(result.iEmployeeNum);
        //console.log(result);
        this.statusServices.saveVehicelEvent(eventDta).subscribe((resultdata: any) => {
          //console.log(resultdata);
          this.statusServices.VehicleEmployeeInActive(this.vehicleAvailable.vehicleID).subscribe((response: any) => {
            
            this.savebutton = false; this.buschangenonrfidvehicleno = ""; this.buschangenonrfidtime = ""; this.buschangenonrfidreason = ""; this.modalService.dismissAll();
            this.messageService.add({ severity: 'success', summary: 'Saved Successfully', detail: '', sticky: false });
            this.retriveVehicleData();
          });

        });

      });


    } else {
      this.requiredmsg = true;
    }
  }
  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }

  }
  Back() {
    this.router.navigate(['vehiclestatusreport']);
  }
  formatDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [day, month, year].join('-');
  }
}
