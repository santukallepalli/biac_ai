import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorDriverModel, VendorDriverListModel } from '../../models/vendordriver.model';
import { VendorDriverService } from '../../services/vendordriver.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { PassServices } from '../../../pass/services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../../../pass/models/passgeneration.model';

@Component({
  selector: 'app-driver-list',
  templateUrl: './driver-list.component.html',
  styleUrls: ['./driver-list.component.css']
})
export class DriverListComponent implements OnInit {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vendordetailslst: Array<VendorDriverListModel>;
  firmReglst: FirmRegistrationModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  passlistmodel: PassModel[] = [];
  vendorId = 0;
  constructor(private router: Router, private route: ActivatedRoute, private messageService: MessageService, private Passervice: PassServices, private vendorDriverservices: VendorDriverService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
    });
  }

  ngOnInit() {
    this.vendordetailslst = [];
    this.retrievevendordetails();
    this.getvenodrFirmList();
    this.vendorDriverservices.VendorDriverreatedObservable.subscribe((resp: boolean) => {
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
          title: 'Vendor Drivers',
          filename: 'vendordrivers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }

        }, {
          extend: 'excel',
          title: 'Vendor Drivers',
          filename: 'vendordrivers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12,13]
          }
        }]


    };

  }
  retrievevendordetails() {
    var unitID = this.authService.getUser().unitId;
    // this.vendorDriverservices.getVendorDriverbyUnitVendorID(unitID,this.vendorId).subscribe((response: any) => {
    //   this.vendordetailslst = response;
    //     this.rerender();
    // });


    this.vendorDriverservices.getByVendorId(this.vendorId).subscribe((venodrlst: VendorDriverListModel[]) => {
      this.Passervice.getpassesByFirmId(String(3), this.vendorId).subscribe((passlst: PassModel[]) => {
        this.passlistmodel = passlst; this.vendordetailslst = [];
        venodrlst.forEach(vendordata => {
          var editflag = true, selectshow = false; var passGenerationId = 0;
          for (const passdata of passlst) {
            if (passdata.passId == vendordata.contractorDriverId && passdata.unitID != unitID && passdata.approvedStatus == 'Approve') {
              selectshow = true;
              passGenerationId = passdata.passGenerationId;
            } else if (passdata.passId == vendordata.contractorDriverId && passdata.unitID == unitID) {
              selectshow = false;
              break;
            }
          }
          editflag = vendordata.unitID == unitID ? false : true;
          this.vendordetailslst.push({ passGenerationId: passGenerationId, contractorDriverId: vendordata.contractorDriverId, contractorId: vendordata.contractorId, unitID: vendordata.unitID, driverName: vendordata.driverName, dateOfBirth: vendordata.dateOfBirth, contactNo: vendordata.contactNo, iDProofType: vendordata.iDProofType, iDProofNo: vendordata.iDProofNo, driverIdLicenseIdAvaliable: vendordata.driverIdLicenseIdAvaliable, driverIdLicenseIdValidity: vendordata.driverIdLicenseIdValidity, driverIdType: vendordata.driverIdType, status: vendordata.status, photo: vendordata.photo, remarks: vendordata.remarks, gender: vendordata.gender, designation: vendordata.designation, village: vendordata.village, vehicleNo: vendordata.vehicleNo, selected: false, editShow: editflag, showselectOption: selectshow });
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
    this.vendorDriverservices.editVendorDriverRequest(DriverId);
  }
  vehicleStatus(Driverdata: VendorDriverModel, status: string) {
    var vehiclStatus = status == "Active" ? 'InActive' : 'Active';
    this.vendorDriverservices.updateStatus(Driverdata.contractorDriverId, vehiclStatus).subscribe((response: any) => {
      Driverdata.status = vehiclStatus;
      // this.rerender();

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

  ApplyPass(pass: PassModel) {
    this.passlistmodel.forEach(data => {
      if (pass.passGenerationId == data.passGenerationId) {
        data.passGenerationId = 0;
        data.submission = "";
        data.approvedStatus = "";
        data.unitID = this.authService.getUser().unitId;
        data.typeOfPass = "New";
        data.unitApproval = "";
        this.Passervice.GetBarCodebyPassID(data.passId, 3).subscribe((response: any) => {
          data.barCodeId = response + "";
          this.Passervice.addPass(data).subscribe((response: any) => {
            this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
            this.retrievevendordetails();
          });
        });

      }
    });
  }

}
