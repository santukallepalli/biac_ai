import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleInsurance } from '../../../models/vehicleinsurance.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VehicleInsuranceService } from '../../../services/vehicleinsurance.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../../auth.service';

@Component({
  selector: 'app-vehicleinsurance-form-edit',
  templateUrl: './vehicleinsurance-form-edit.component.html',
  styleUrls: ['./vehicleinsurance-form-edit.component.css']
})
export class VehicleinsuranceFormEditComponent implements OnInit {

  insuranceForm: FormGroup;
  @Input() details: VehicleInsurance;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedfittId: number; selectedinsuranceId = 0;
  vendorbuslst: Array<Vendorbuses>;
  vehiclereglst = []; currentDate = new Date(); firmReglst: FirmRegistrationModel[] = [];
  vendorId = 0;vehicleRegId=0;selectedDocument: File;documentUpload="";status=true;
  constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private insuranceService: VehicleInsuranceService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {

  }
  ngOnInit() {
    this.createForm();
    const startDateIn = new Date();
    this.insuranceForm.get('insuranceValidUpto').setValue(startDateIn);
    this.insuranceForm.get('isInsuranceSubmitted').setValue('true');
    this.insuranceForm.get('isInsuranceValid').setValue('true');
    this.selectedinsuranceId = 0;
    //this.getVindorbuses()
    this.getVehicleRegNo();
    ; this.getvenodrFirmList();
    this.route.queryParams.subscribe(params => {
      this.vehicleRegId = params["firmregId"];
      this.insuranceService.getVehicleinsurancebyRegId(this.vehicleRegId).subscribe((fitnessdata: VehicleInsurance) => {
        this.populateInsurancesnDetais(fitnessdata);
        console.log(fitnessdata);
      });

    });

  }
  createForm() {
    this.insuranceForm = this.fb.group({
      //  vendorId: ['', Validators.required],
      vehicleRegId: ['', Validators.required],
      insuranceCompanyName: ['', Validators.required],
      basicPremium: ['', Validators.required],
      taxes: ['', Validators.required],
      insuranceValidUpto: ['', Validators.required],
      isInsuranceSubmitted: ['', Validators.required],
      isInsuranceValid: ['', Validators.required],
      remarks: ['', Validators.required],
    });

    if (this.insuranceForm.valid) {
      this.disabled = true;
    }
  }
  onSelectedDocChange(event) {
    if (event.target.files.length > 0) {
      this.selectedDocument = event.target.files[0];
    }
  }
  populateInsurancesnDetais(getDetails: VehicleInsurance) {
    this.vendorId=getDetails.vendorId;
    this.selectedinsuranceId=getDetails.vehicleInsuranceId;
    // this.insuranceForm.get("vendorId").setValue(getDetails.vendorId);
    this.insuranceForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
    this.insuranceForm.get("insuranceCompanyName").setValue(getDetails.insuranceCompanyName);
    this.insuranceForm.get("basicPremium").setValue(getDetails.basicPremium);
    this.insuranceForm.get("taxes").setValue(getDetails.taxes);
    //const insuranceValidUpto = new Date(getDetails.insuranceValidUpto);
    this.insuranceForm.get("insuranceValidUpto").setValue(getDetails.insuranceValidUpto);
    this.insuranceForm.get("isInsuranceSubmitted").setValue(getDetails.isInsuranceSubmitted + "");
    this.insuranceForm.get("isInsuranceValid").setValue(getDetails.isInsuranceValid + "");
    this.insuranceForm.get("remarks").setValue(getDetails.remarks);
    this.documentUpload=getDetails.documentUpload;
    this.status=getDetails.isActive;
    this.getVehicleRegNo();
  }
  registerInsurance() {
    if (this.insuranceForm.valid) {
      this.requiredmsg = false;
      const InsuranceData = this.insuranceForm.value;
      InsuranceData.insuranceValidUpto = this.formatDate(this.insuranceForm.get("insuranceValidUpto").value);
      InsuranceData.vendorId = this.vendorId;
      InsuranceData.unitID = this.authService.getUser().unitId;
      InsuranceData.vehicleInsuranceId = this.selectedinsuranceId;
      InsuranceData.vehicleRegId=this.vehicleRegId;
      InsuranceData.documentUpload=this.documentUpload;
      InsuranceData.isActive=this.status;
      this.insuranceService.addVehicleinsurance(InsuranceData).subscribe((response: any) => {
        if (response) {
          const uploadImageData = new FormData();
          uploadImageData.append('vehicleInsuranceId', response.vehicleInsuranceId);
          if (this.selectedDocument != undefined || this.selectedDocument!=null) {
              uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
              this.insuranceService.uploadDocument(uploadImageData).subscribe((response: any) => {
                  this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance update successfully', detail: '', sticky: false });
            this.insuranceService.notifyVehicleinsuranceCreated();
              });
          } else{
            this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance update successfully', detail: '', sticky: false });
            this.insuranceService.notifyVehicleinsuranceCreated();
          }
            this.formreset();
            this.selectedinsuranceId = 0;

        }
      });
    }
    else {
      this.requiredmsg = true;
    }
  }
  formreset() {
    this.insuranceForm.reset();
    // this.insuranceForm.get('vendorId').setValue('');
    this.insuranceForm.get('vehicleRegId').setValue('');
    const startDateIn = new Date();
    this.insuranceForm.get('insuranceValidUpto').setValue(this.formatDate(startDateIn));
    this.insuranceForm.get('isInsuranceSubmitted').setValue('true');
    this.insuranceForm.get('isInsuranceValid').setValue('true');
  }
  getVindorbuses() {
    this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
      if (response) {
        this.vendorbuslst = response;
        console.log(this.vendorbuslst);
      }
    });
  }
  getVehicleRegNo() {
    // var vendorid=this.insuranceForm.get('vendorId').value;
    //this.insuranceForm.get('vehicleRegId').setValue('');
    this.vehiclereglst=[];
       var unitid = this.authService.getUser().unitId;
       this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: any) => {
        if (response) {
            this.vehiclereglst = [];
            response.forEach(element => {
                if (element.unitID == unitid && element.isActive==true) {
                    this.vehiclereglst.push(element);
                }
            });

            //this.vehiclereglst = this.vehiclereglst.filter(status=>status.isActive==true);
        }
    })
  }
  getvenodrFirmList() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      
      this.firmReglst = response;

    });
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
} 
