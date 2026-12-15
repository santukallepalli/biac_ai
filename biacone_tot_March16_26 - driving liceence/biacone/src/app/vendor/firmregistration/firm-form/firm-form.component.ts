import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { from } from 'rxjs';
import { FirmRegistrationModel, ContractAgencyStaff, MContractRequest, ContractAgency } from '../../models/firmregistration.model';
import { FirmRegistrationService } from '../../services/firmregistration.service';
import { FirmRegistrationStffService } from '../../services/firmregistrationstaff.service';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';
import { AuthService } from '../../../auth.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { VendorTypeMasterModel } from '../../models/vendortypemaster.model';
import { vendortypemasterService } from '../../services/vendortypemaster.service';
@Component({
  selector: 'app-firm-form',
  templateUrl: './firm-form.component.html',
  styleUrls: ['./firm-form.component.css']
})
export class FirmFormComponent implements OnInit {
  firmregistraionform: FormGroup;

  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedContracId = 0;
  vehiclereglst = []; currentDate = new Date(); firmRegId = 0; firmStatus = ""; firmsubmit = ""; firmrejectedRemarks = ""; firmisApproved = false;
  staffunitId = 0; staffID = 0; disableform = false; savebutton = false; workunitId = 0; approvalfirmID = 0;
  securitySubmission = "Not Applied"; clearanceSubmission = "Not Applied"; hodAdminApprovalSubmission = "Not Applied";
  firmregdetails: Array<FirmRegistrationModel>;
  minimumDate = new Date();
  cities = [];
  selectedItems = [];
  dropdownSettings = {};
  closeResult: string;
  vendormasterlst: VendorTypeMasterModel[] = [];
  constructor(private fb: FormBuilder, private firmegSerive: FirmRegistrationService, private firmegStaffSerive: FirmRegistrationStffService, private messageService: MessageService, private router: Router, private authService: AuthService, private modalService: NgbModal, private vehiclemasterServices: vendortypemasterService) {
    this.createForm();
    this.firmregistraionform.get('shiftTimings').setValue('');
    this.firmregistraionform.get('whetherFirmIs').setValue('');
    const startDateIn = new Date();
    //this.firmregistraionform.get('contractLicense').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('contractLicenseExpiryDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('fromDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('toDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('dateOfEstablishment').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('periodOfWork').setValue(0);


  }

  ngOnInit() {
    this.firmregdetails = [];
    this.vendormasterlst = [];
    this.retrievemasterdetails();
    this.retrievefirmregdetails();
    this.cities = [
      { item_id: 'A', item_text: 'A' },
      { item_id: 'B', item_text: 'B' },
      { item_id: 'C', item_text: 'C' },
      { item_id: 'GEN', item_text: 'GEN' },
    ];
    this.shiftFun();
    this.firmegSerive.firmregistrationActionObservable.subscribe((contractId: number) => {
      if (contractId) {
        this.selectedContracId = contractId;
        this.GetFirmRegData();
      }
      this.requiredmsg = false;
    });
    if (sessionStorage.getItem("FirmId") != null) {
      this.selectedContracId = Number(sessionStorage.getItem("FirmId"));
      sessionStorage.removeItem("FirmId");
      this.GetFirmRegData();
    };
  }
  GetFirmRegData() {
    this.firmegSerive.getfirmregistration(this.selectedContracId).subscribe((firmregData: FirmRegistrationModel) => {
      var unitID = this.authService.getUser().unitId;
      this.disableform = unitID == firmregData.unitID ? false : true;
      this.firmegStaffSerive.getfirmRegStaffValues(unitID, this.selectedContracId).subscribe((staffData: any) => {
        this.populateStaffdata(staffData[0]);
      });
      this.populateFirmData(firmregData);

    });
  }

  shiftFun() {

    //this.selectedItems = [{ item_id: 'A', item_text: 'A' }, { item_id: 'C', item_text: 'C' }];
    this.dropdownSettings = {
      singleSelection: false,
      idField: 'item_id',
      textField: 'item_text',
      selectAllText: 'Select All',
      unSelectAllText: 'UnSelect All',
      itemsShowLimit: 3,
      // allowSearchFilter: this.ShowFilter
    };

  }

  //   onItemSelect(item: any) {
  //     console.log('onItemSelect', item);
  // }
  // onSelectAll(items: any) {
  //     console.log('onSelectAll', items);
  // }
  // onDeSelect(item:any){
  //   this.selectedItems.forEach(element => {
  //     if(element.item_id=item.item_id){
  //       thi
  //     }
  //   });
  //  // delete this.selectedContracId[]
  // }


  getperiodOfWork() {
    var months = this.monthDiff(new Date(this.firmregistraionform.value.fromDate), new Date(this.firmregistraionform.value.toDate))
    this.firmregistraionform.get('periodOfWork').setValue(months);
  }
  monthDiff(d1: Date, d2: Date) {
    var months;
    d2.setDate(d2.getDate() + 1);
    months = (d2.getFullYear() - d1.getFullYear()) * 12;
    months -= d1.getMonth() + 1;
    months += d2.getMonth();
    // edit: increment months if d2 comes later in its month than d1 in its month
    if (d2.getDate() >= d1.getDate())
      months++
    // end edit
    return months <= 0 ? 0 : months;


  }

  formreset() {
    this.firmregistraionform.reset();
    this.firmregistraionform.get('shiftTimings').setValue('');
    this.firmregistraionform.get('whetherFirmIs').setValue('');
    const startDateIn = new Date();
    // this.firmregistraionform.get('contractLicense').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('contractLicenseExpiryDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('fromDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('toDate').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('dateOfEstablishment').setValue(this.formatDate(startDateIn));
    this.firmregistraionform.get('periodOfWork').setValue(0);
    this.selectedItems = [];
    this.shiftFun();
    this.firmregistraionform.get('shiftTimings').setValue(this.selectedItems);
    this.firmregistraionform.get('vendorTypeMasterId').setValue('');
  }
  populateFirmData(FirmData: FirmRegistrationModel) {
    this.firmStatus = FirmData.status; this.firmsubmit = FirmData.submission; this.firmrejectedRemarks = FirmData.rejectedRemarks; this.firmisApproved = FirmData.isApproved;
    this.securitySubmission = FirmData.securitySubmission; this.clearanceSubmission = FirmData.clearanceSubmission; this.hodAdminApprovalSubmission = FirmData.hodAdminApprovalSubmission;
    this.workunitId = FirmData.unitID;
    this.approvalfirmID = FirmData.contractorId;
    this.firmregistraionform.get('firmName').setValue(FirmData.firmName);
    this.firmregistraionform.get('shortName').setValue(FirmData.shortName);
    this.firmregistraionform.get('dateOfEstablishment').setValue(this.formatDate(FirmData.dateOfEstablishment));
    this.firmregistraionform.get('presentAddress').setValue(FirmData.presentAddress);
    this.firmregistraionform.get('permanentAddress').setValue(FirmData.permanentAddress);
    this.firmregistraionform.get('contactNo').setValue(FirmData.contactNo);
    this.firmregistraionform.get('email').setValue(FirmData.email);
    this.firmregistraionform.get('whetherFirmIs').setValue(FirmData.whetherFirmIs);
    this.firmregistraionform.get('nameOfOwner').setValue(FirmData.nameOfOwner);
    this.firmregistraionform.get('contractLicenseNo').setValue(FirmData.contractLicenseNo);
    //this.firmregistraionform.get('contractLicense').setValue(FirmData.contractLicense);
    this.firmregistraionform.get('contractLicenseExpiryDate').setValue(FirmData.contractLicenseExpiryDate);
    this.firmregistraionform.get('natureOfContractWork').setValue(FirmData.natureOfContractWork);
    this.firmregistraionform.get('periodOfWork').setValue(FirmData.periodOfWork);
    this.firmregistraionform.get('fromDate').setValue(FirmData.fromDate);
    this.firmregistraionform.get('toDate').setValue(FirmData.toDate);
    this.firmregistraionform.get('remarks').setValue(FirmData.remarks);
    this.firmregistraionform.get('panNumber').setValue(FirmData.panNumber);
    this.firmregistraionform.get('vendorTypeMasterId').setValue(FirmData.vendorTypeMasterId);

  }
  populateStaffdata(staffData: ContractAgencyStaff) {
    this.selectedItems = [];
    if (staffData != undefined) {
      this.staffunitId = staffData.unitID; this.staffID = staffData.contractAgencyStaffId;
      this.firmregistraionform.get('noOfSupervisingStaff').setValue(staffData.noOfSupervisingStaff);
      this.firmregistraionform.get('noOfWorkers').setValue(staffData.noOfWorkers);
      this.firmregistraionform.get('noOfContractDrivers').setValue(staffData.noOfContractDrivers);
      this.firmregistraionform.get('noOfContractVehicles').setValue(staffData.noOfContractVehicles);
      if (staffData.shiftTimings != null) {
        staffData.shiftTimings.split(',').forEach(value => {
          this.selectedItems.push({ item_id: value, item_text: value });
        });
      }
      this.shiftFun();
      this.firmregistraionform.get('shiftTimings').setValue(this.selectedItems);
      //this.firmregistraionform.get('noOfTemporaryPassesObtainedFromUnit').setValue(staffData.noOfTemporaryPassesObtainedFromUnit);
    }
    else {
      this.staffID = 0;
      this.firmregistraionform.get('shiftTimings').setValue(this.selectedItems);
      this.firmregistraionform.get('noOfSupervisingStaff').setValue(0);
      this.firmregistraionform.get('noOfWorkers').setValue(0);
      this.firmregistraionform.get('noOfContractDrivers').setValue(0);
      this.firmregistraionform.get('noOfContractVehicles').setValue(0);
      //this.firmregistraionform.get('noOfTemporaryPassesObtainedFromUnit').setValue(0);
    }

  }
  createForm() {
    this.firmregistraionform = this.fb.group({
      firmName: ['', Validators.required],
      shortName: ['', Validators.required],
      dateOfEstablishment: ['', Validators.required],
      presentAddress: ['', Validators.required],
      permanentAddress: ['', Validators.required],
      contactNo: ['', Validators.required],
      email: ['', Validators.required],
      whetherFirmIs: ['', Validators.required],
      nameOfOwner: ['', Validators.required],
      contractLicenseNo: ['', Validators.required],
      //contractLicense: ['', Validators.required],
      contractLicenseExpiryDate: ['', Validators.required],
      natureOfContractWork: ['', Validators.required],
      periodOfWork: ['', Validators.required],
      fromDate: ['', Validators.required],
      toDate: ['', Validators.required],
      shiftTimings: ['', Validators.required],
      noOfSupervisingStaff: ['', Validators.required],
      noOfWorkers: ['', Validators.required],
      noOfContractDrivers: ['', Validators.required],
      noOfContractVehicles: ['', Validators.required],
      //noOfTemporaryPassesObtainedFromUnit: ['', Validators.required],
      panNumber: ['', Validators.required],
      remarks: ['', Validators.required],
      vendorTypeMasterId: ['', Validators.required],

    });

    if (this.firmregistraionform.valid) {
      this.disabled = true;
    }

  }
  SaveFirm() {

    if (this.firmregistraionform.valid) {
      const FirmRegData = this.firmregistraionform.value;
      FirmRegData.contractorId = this.selectedContracId;
      FirmRegData.unitID = this.authService.getUser().unitId;
      const contratRequest = new MContractRequest();
      const agency = new ContractAgency();
      agency.contractorId = this.selectedContracId;
      agency.unitID = this.workunitId == 0 ? this.authService.getUser().unitId : this.workunitId;
      agency.firmName = this.firmregistraionform.value.firmName;
      agency.shortName = this.firmregistraionform.value.shortName;
      agency.presentAddress = this.firmregistraionform.value.presentAddress;
      agency.permanentAddress = this.firmregistraionform.value.permanentAddress;
      agency.contactNo = this.firmregistraionform.value.contactNo;
      agency.email = this.firmregistraionform.value.email;
      agency.whetherFirmIs = this.firmregistraionform.value.whetherFirmIs;
      agency.nameOfOwner = this.firmregistraionform.value.nameOfOwner;
      agency.contractLicenseNo = this.firmregistraionform.value.contractLicenseNo;
      //agency.contractLicense = this.firmregistraionform.value.contractLicense;
      agency.contractLicenseExpiryDate = this.firmregistraionform.value.contractLicenseExpiryDate;
      agency.natureOfContractWork = this.firmregistraionform.value.natureOfContractWork;
      agency.periodOfWork = this.firmregistraionform.value.periodOfWork;
      agency.fromDate = this.firmregistraionform.value.fromDate;
      agency.toDate = this.firmregistraionform.value.toDate;
      agency.remarks = this.firmregistraionform.value.remarks;
      agency.dateOfEstablishment = this.firmregistraionform.value.dateOfEstablishment;
      agency.panNumber = this.firmregistraionform.value.panNumber;
      agency.securitySubmission = this.securitySubmission; agency.clearanceSubmission = this.clearanceSubmission; agency.hodAdminApprovalSubmission = this.hodAdminApprovalSubmission;
      agency.vendorTypeMasterId = this.firmregistraionform.value.vendorTypeMasterId;
      const staff = new ContractAgencyStaff();
      var shiftvalues = this.firmregistraionform.value.shiftTimings; var shiftselvalues = "";
      shiftvalues.forEach(val => {
        shiftselvalues += val.item_id + ",";
      });
      staff.shiftTimings = shiftselvalues.substring(0, shiftselvalues.length - 1);
      staff.noOfSupervisingStaff = this.firmregistraionform.value.noOfSupervisingStaff;
      staff.noOfWorkers = this.firmregistraionform.value.noOfWorkers;
      staff.noOfContractDrivers = this.firmregistraionform.value.noOfContractDrivers;
      staff.noOfContractVehicles = this.firmregistraionform.value.noOfContractVehicles;
      //staff.noOfTemporaryPassesObtainedFromUnit = this.firmregistraionform.value.noOfTemporaryPassesObtainedFromUnit;
      staff.unitID = this.authService.getUser().unitId;
      staff.contractAgencyStaffId = this.staffID;

      console.log(contratRequest);
      if (this.selectedContracId == 0) {
        agency.isApproved = false;
        //FirmRegData.status = "Pending"; 
        agency.rejectedRemarks = "";
        agency.submission = "Not Applied";
        contratRequest.contractAgency = agency;
        contratRequest.contractAgencyStaff = staff; var flag = true;
        this.firmregdetails.forEach(element => {
          if (element.firmName == agency.firmName && element.contactNo == agency.contactNo && element.contractLicenseNo == agency.contractLicenseNo) {
            flag = false;
          }
        });
        if (flag == true) {
          this.firmegSerive.addfirmregistration(agency).subscribe((contractdata: ContractAgency) => {
            staff.contractorId = contractdata.contractorId; this.savebutton = true;
            this.approvalfirmID = contractdata.contractorId;
            this.firmegStaffSerive.addfirmRegStaff(staff).subscribe((response: any) => {
              this.messageService.add({ severity: 'success', summary: 'Firm Registration added Successfully', detail: '', sticky: false });
              this.selectedContracId = 0;
              this.firmegSerive.notifyfirmregistrationCreated();
              this.disableform = false; this.savebutton = false;
              this.formreset();

            });

          });
        } else {
          this.messageService.add({ severity: 'error', summary: 'This Vendor is already exist', detail: '', sticky: false });
        }
      }
      else {
        agency.status = this.firmStatus; agency.submission = this.firmsubmit; agency.rejectedRemarks = this.firmrejectedRemarks; agency.isApproved = this.firmisApproved;
        contratRequest.contractAgency = agency;
        contratRequest.contractAgencyStaff = staff; this.savebutton = true;
        this.firmegSerive.addfirmregistration(agency).subscribe((contractdata: ContractAgency) => {
          staff.contractorId = contractdata.contractorId;
          this.firmegStaffSerive.addfirmRegStaff(staff).subscribe((response: any) => {
            this.messageService.add({ severity: 'success', summary: 'Firm Registration update Successfully', detail: '', sticky: false });
            this.selectedContracId = 0;
            this.firmegSerive.notifyfirmregistrationCreated();
            this.disableform = false; this.savebutton = false;
            this.formreset();
          });

        });
      }
    }
    else {
      this.messageService.add({ severity: 'error', summary: 'please fill all the fields', detail: '', sticky: false });
    }
  }
  retrievefirmregdetails() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      
      this.firmregdetails = response;

    });
  }
  securityclearence() {
    if (this.approvalfirmID == 0) {
      this.messageService.add({ severity: 'error', summary: 'please submit the firm', detail: '', sticky: false });
    }
    else {
      this.router.navigate(['securityclearence'], { queryParams: { firmregId: this.approvalfirmID } });
    }
  }
  GotoVendor() {
    this.router.navigate(['vendorvehicles'], { queryParams: { firmregId: this.selectedContracId, noofcount: this.firmregistraionform.value.noOfContractVehicles } });
  }
  GotoVendorworker() {
    this.router.navigate(['venodrworker'], { queryParams: { firmregId: this.selectedContracId, noofcount: this.firmregistraionform.value.noOfWorkers } });
  }
  GotoVendorsupervisor() {
    this.router.navigate(['venodrsupervisor'], { queryParams: { firmregId: this.selectedContracId, noofcount: this.firmregistraionform.value.noOfSupervisingStaff } });
  }
  GotoVendorDriver() {
    this.router.navigate(['vendordriver'], { queryParams: { firmregId: this.selectedContracId, noofcount: this.firmregistraionform.value.noOfContractDrivers } });
  }
  numberOnly(event): boolean {
    const charCode = (event.which) ? event.which : event.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57)) {
      return false;
    }
    return true;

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

    return [year, month, day].join('-');
  }
  ShowInstructions(content) {

    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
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
  retrievemasterdetails() {
    this.vehiclemasterServices.getallvendortypemaster().subscribe((masterlst: VendorTypeMasterModel[]) => {
      masterlst.forEach(item => {
        if (item.status === 'Active') {
          this.vendormasterlst.push(item);
        }
      });
    });
  }
}
