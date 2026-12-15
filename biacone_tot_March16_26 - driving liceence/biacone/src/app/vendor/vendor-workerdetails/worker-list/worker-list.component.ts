import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorworkerModel, VendorworkerListModel } from '../../models/vendorworker.model';
import { VendorWorkerService } from '../../services/vendorworker.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { PassServices } from '../../../pass/services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../../../pass/models/passgeneration.model';

@Component({
  selector: 'app-worker-list',
  templateUrl: './worker-list.component.html',
  styleUrls: ['./worker-list.component.css']
})
export class WorkerListComponent implements OnInit {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vendordetailslst: Array<VendorworkerListModel>;
  firmReglst: FirmRegistrationModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  passlistmodel: PassModel[] = [];
  vendorId = 0;
  constructor(private router: Router, private route: ActivatedRoute, private messageService: MessageService, private passservice: PassServices, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
    });
  }

  ngOnInit() {

    this.vendorworkerservices.VendorWorkerreatedObservable.subscribe((resp: boolean) => {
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
          title: 'Vendor Workers',
          filename: 'vendorworkers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }

        }, {
          extend: 'excel',
          title: 'Vendor Workers',
          filename: 'vendorworkers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
          }
        }]


    };
    this.vendordetailslst = [];
    this.retrievevendordetails();
    this.getvenodrFirmList();
  }
  retrievevendordetails() {
    var unitID = this.authService.getUser().unitId; this.passlistmodel = [];
    // this.vendorworkerservices.getVendorWorkerbyUnitVendorID(unitID,this.vendorId).subscribe((response: any) => {
    //   this.vendordetailslst = response;
    //     this.rerender();

    // });
    //this.rerender();
    this.vendorworkerservices.getByVendorId(this.vendorId).subscribe((venodrlst: VendorworkerListModel[]) => {
      this.passservice.getpassesByFirmId(String(1), this.vendorId).subscribe((passlst: PassModel[]) => {
        this.passlistmodel = passlst; this.vendordetailslst = [];
        venodrlst.forEach(vendordata => {
          var editflag = true, selectshow = false; var passGenerationId = 0;
          console.log(vendordata);
          for (const passdata of passlst) {
            if (passdata.passId == vendordata.contractorWorkerId && passdata.unitID != unitID && passdata.approvedStatus == 'Approve') {
              selectshow = true;
              passGenerationId = passdata.passGenerationId;
            } else if (passdata.passId == vendordata.contractorWorkerId && passdata.unitID == unitID) {
              selectshow = false;
              break;
            }
          }
          editflag = vendordata.unitID == unitID ? false : true;
          this.vendordetailslst.push({ passGenerationId: passGenerationId, contractorWorkerId: vendordata.contractorWorkerId, contractorId: vendordata.contractorId, unitID: vendordata.unitID, nameOfWorker: vendordata.nameOfWorker, village: vendordata.village, iDProofType: vendordata.iDProofType, iDProofNo: vendordata.iDProofNo, vehicleNo: vendordata.vehicleNo, photo: vendordata.photo, remarks: vendordata.remarks, status: vendordata.status, designation: vendordata.designation, contactNo: vendordata.contactNo, gender: vendordata.gender, selected: false, editShow: editflag, showselectOption: selectshow });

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
    this.vendorworkerservices.editVendorWorkerRequest(DriverId);
  }
  vehicleStatus(WorkerData: VendorworkerModel, status: string) {
    var vehiclStatus = status == "Active" ? 'InActive' : 'Active';
    this.vendorworkerservices.updateStatus(WorkerData.contractorWorkerId, vehiclStatus).subscribe((response: any) => {
      WorkerData.status = vehiclStatus;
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
        this.passservice.GetBarCodebyPassID(data.passId, 1).subscribe((response: any) => {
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
