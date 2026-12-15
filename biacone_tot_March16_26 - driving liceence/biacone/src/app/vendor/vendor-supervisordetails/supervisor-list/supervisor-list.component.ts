import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorSupervisorModel, VendorSupervisorListModel } from '../../models/vendorsupervisor.model';
import { VendorSupervisorService } from '../../services/vendorsupervisor.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { PassServices } from '../../../pass/services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../../../pass/models/passgeneration.model';

@Component({
  selector: 'app-supervisor-list',
  templateUrl: './supervisor-list.component.html',
  styleUrls: ['./supervisor-list.component.css']
})
export class SupervisorListComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vendordetailslst: Array<VendorSupervisorListModel>;
  firmReglst: FirmRegistrationModel[] = [];
  dtTrigger: Subject<any> = new Subject();passlistmodel:PassModel[]=[];

  vendorId = 0;
  constructor(private router: Router, private route: ActivatedRoute, private passservice: PassServices,private messageService: MessageService, private vendorsuperService: VendorSupervisorService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
    });
  }

  ngOnInit() {
    this.vendordetailslst = [];
    this.retrievevendordetails();
    this.getvenodrFirmList();
    this.vendorsuperService.VendorSupervisorreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrievevendordetails();
      }
    });
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        'print',
        {
          extend: 'pdf',
          title: 'Vendor Super Visor',
          filename: 'vendorsupervisor',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }

        }, {
          extend: 'excel',
          title: 'Vendor Super Visor',
          filename: 'vendorsupervisor',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7,8,9,10,11,12,13,14]
          }
        }]


    };

  }
  retrievevendordetails() {
    var unitID = this.authService.getUser().unitId; this.passlistmodel=[];
    // this.vendorsuperService.getVendorSupervisorbyUnitVendorID(unitID, this.vendorId).subscribe((response: any) => {
    //   this.vendordetailslst = response;
    //   this.rerender();

    // });

    this.vendorsuperService.getByVendorId(this.vendorId).subscribe((venodrlst: VendorSupervisorListModel[]) => {
      this.passservice.getpassesByFirmId(String(2),  this.vendorId).subscribe((passlst: PassModel[]) => {
        this.passlistmodel=passlst;this.vendordetailslst = [];
        venodrlst.forEach(vendordata => {
          var editflag = true, selectshow = false;var passGenerationId=0;
          for(const passdata of passlst){
            if (passdata.passId == vendordata.contractorSupervisoryId && passdata.unitID != unitID && passdata.approvedStatus=='Approve') {
              selectshow = true;
              passGenerationId=passdata.passGenerationId;
            }else if(passdata.passId == vendordata.contractorSupervisoryId && passdata.unitID == unitID){
              selectshow = false;
              break;
            }
          }
          
          editflag = vendordata.unitID == unitID ? false : true;
          this.vendordetailslst.push({passGenerationId:passGenerationId, contractorSupervisoryId: vendordata.contractorSupervisoryId, contractorId: vendordata.contractorId, unitID: vendordata.unitID, nameOfSupervisor: vendordata.nameOfSupervisor, designation: vendordata.designation, contactNo: vendordata.contactNo, iDProofType: vendordata.iDProofType, iDProofNo: vendordata.iDProofNo, driverPhoneNo: vendordata.driverPhoneNo, country: vendordata.country, passportNo: vendordata.passportNo, visaType: vendordata.visaType, visaNo: vendordata.visaNo, personalVehicleRegNo: vendordata.personalVehicleRegNo, remarks: vendordata.remarks, status: vendordata.status, photo: vendordata.photo, village: vendordata.village,gender:vendordata.gender, selected: false, editShow: editflag,showselectOption:selectshow });
        });
        this.rerender();
      });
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
  editDriver(DriverId: number) {
    this.vendorsuperService.editVendorSupervisorRequest(DriverId);
  }
  vehicleStatus(Driverdata: VendorSupervisorModel, status: string) {
    var vehiclStatus = status == "Active" ? 'InActive' : 'Active';
    this.vendorsuperService.updateStatus(Driverdata.contractorSupervisoryId, vehiclStatus).subscribe((response: any) => {
      Driverdata.status = vehiclStatus;
      //this.rerender();
    });
  }
  getvenodrFirmList() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      
      this.firmReglst = response;

    });
  }
  GetVendroName(vendorId: number) {
    for (const data of this.firmReglst) {
      if (data.contractorId == vendorId) {
        return data.firmName;
      }
    }
    return '';
  }
  ApplyPass(pass:PassModel){
    this.passlistmodel.forEach(data => {
      if(pass.passGenerationId==data.passGenerationId){
        data.passGenerationId=0;
        data.submission="";
        data.approvedStatus="";
        data.unitID = this.authService.getUser().unitId;
        data.typeOfPass = "New";
        data.unitApproval="";
        this.passservice.GetBarCodebyPassID(data.passId, 2).subscribe((response: any) => {
          data.barCodeId = response + "";
          this.passservice.addPass(data).subscribe((response: any) => {
            this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
            this.retrievevendordetails();
          });
        });
        
      }
    });
  }


}

