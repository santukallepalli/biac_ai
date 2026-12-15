import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleOthersModel } from '../../models/vehicleothers.model';
import { VehicleRegistration } from '../../models/vehicleregistration.model';

import { VehicleRegistrationService } from '../../services/vehicleregistration.service';
import { VehicleOthersService } from '../../services/vehicleothers.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../auth.service';

@Component({
  selector: 'app-vehicleothers-form',
  templateUrl: './vehicleothers-form.component.html',
  styleUrls: ['./vehicleothers-form.component.css']
})
export class VehicleothersFormComponent implements OnInit {

  OthersForm: FormGroup;
  @Input() details: VehicleOthersModel;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedOtherId: number;
  vendorId = 0;
  vehiclereglst = []; currentDate = new Date(); firmReglst: FirmRegistrationModel[] = []; status = 'Active';
  othersdetails: Array<VehicleOthersModel>;
  constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private registrationService: VehicleRegistrationService, private vehicleOthersservices: VehicleOthersService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
    });
  }

  ngOnInit() {
    this.createForm();

    this.selectedOtherId = 0;
    //this.getVindorbuses();
    this.getVehicleRegNo();
    this.retrieveOtherdetails();
    this.vehicleOthersservices.VehicleOthersActionObservable.subscribe((otherId: number) => {
      if (otherId) {
        this.selectedOtherId = otherId;
        this.vehicleOthersservices.getVehicleOthers(otherId).subscribe((Otherdetails: VehicleOthersModel) => {
          this.populateDetails(Otherdetails);
        });
      }
      this.requiredmsg = false;
    });
    this.vehicleOthersservices.VehicleOthersCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrieveOtherdetails();
      }
    });
    this.registrationService.VehicleregistrationCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.getVehicleRegNo();
      }
    });
  }

  createForm() {
    this.OthersForm = this.fb.group({
      // vendorId: ['', Validators.required],
      registrationId: ['', Validators.required],
      driverName: ['', Validators.required],
      driverIdentityType: ['', Validators.required],
      driverIdentityNo: ['', Validators.required],
      driverPhoneNo: ['', Validators.required],
      optingDriverName: [''],
      optingDriverIdentityNo: [''],
      remarks: [],
      vehicleFor: ['', Validators.required],
      optingDriverIdentityType: [''],
      optingDriverPhoneNo: ['']
    });

    if (this.OthersForm.valid) {
      this.disabled = true;
    }

  }
  retrieveOtherdetails() {
    var unitID = this.authService.getUser().unitId;
    this.vehicleOthersservices.getByUnitId(unitID).subscribe((response: any) => {
      this.othersdetails = [];
      this.othersdetails = response;
    });
  }
  populateDetails(getDetails: VehicleOthersModel) {
    //this.OthersForm.get("vendorId").setValue(getDetails.vendorId);
    this.OthersForm.get("registrationId").setValue(getDetails.registrationId);
    this.OthersForm.get('registrationId').disable();
    this.OthersForm.get("driverName").setValue(getDetails.driverName);
    this.OthersForm.get("driverIdentityType").setValue(getDetails.driverIdentityType);
    this.OthersForm.get("driverIdentityNo").setValue(getDetails.driverIdentityNo);
    this.OthersForm.get("driverPhoneNo").setValue(getDetails.driverPhoneNo);
    this.OthersForm.get("optingDriverName").setValue(getDetails.optingDriverName);
    this.OthersForm.get("optingDriverIdentityNo").setValue(getDetails.optingDriverIdentityNo);
    this.OthersForm.get("remarks").setValue(getDetails.remarks);
    this.OthersForm.get("vehicleFor").setValue(getDetails.vehicleFor);
    this.OthersForm.get("optingDriverIdentityType").setValue(getDetails.optingDriverIdentityType);
    this.OthersForm.get("optingDriverPhoneNo").setValue(getDetails.optingDriverPhoneNo);
    this.status = getDetails.status;
    this.getVehicleRegNo();

  }
  registerOthers() {
    if (this.OthersForm.valid) {
      this.requiredmsg = false;
      const OthersData = this.OthersForm.value;
      OthersData.unitID = this.authService.getUser().unitId;
      OthersData.vendorId = this.vendorId;
      OthersData.registrationId=this.OthersForm.get("registrationId").value;
      if (this.selectedOtherId == 0) {
        var vehicleregId = Number(this.OthersForm.get("registrationId").value); var regflag = true;
        for (let data in this.othersdetails) {
          if (vehicleregId == this.othersdetails[data].registrationId) {
            regflag = false
          }
        }
        if (regflag) {
          OthersData.vehicleOthersId = this.selectedOtherId;
          OthersData.status = this.status;
          this.vehicleOthersservices.addVehicleOthers(OthersData).subscribe((response: any) => {
            if (response) {
              this.messageService.add({ severity: 'success', summary: 'Vehicle Others added successfully', detail: '', sticky: false });
              this.vehicleOthersservices.notifyVehicleOthersCreated();
              this.selectedOtherId = 0;
              this.formreset();
         

            }
          });
        } else {
          this.messageService.add({ severity: 'error', summary: 'This vehicle registraion number already exist', detail: '', sticky: false });
        }
      }
      else {
        OthersData.vehicleOthersId = this.selectedOtherId;
        OthersData.status = this.status;
        this.vehicleOthersservices.addVehicleOthers(OthersData).subscribe((response: any) => {
          this.vehicleOthersservices.notifyVehicleOthersCreated();
          this.messageService.add({ severity: 'success', summary: 'Vehicle Others update successfully', detail: '', sticky: false });
          this.selectedOtherId = 0;
          this.formreset();
        });
      }
    }
    else {
      this.requiredmsg = true;
    }
  }
  formreset() {
    //this.OthersForm.reset();
    //this.OthersForm.get('vendorId').setValue('');
    if (this.selectedOtherId != 0) {
      this.OthersForm.get('registrationId').disable();
    } else {
      this.OthersForm.get('registrationId').setValue('');
      this.OthersForm.get('registrationId').enable();
    }
    this.OthersForm.get('vehicleFor').setValue('');
    this.OthersForm.get('optingDriverIdentityType').setValue('');
    this.OthersForm.get('driverIdentityType').setValue('');

    this.OthersForm.get("driverName").setValue('');
    this.OthersForm.get("driverIdentityNo").setValue('');
    this.OthersForm.get("driverPhoneNo").setValue('');
    this.OthersForm.get("optingDriverName").setValue('');
    this.OthersForm.get("optingDriverIdentityNo").setValue('');
    this.OthersForm.get("remarks").setValue('');
    this.OthersForm.get("optingDriverIdentityType").setValue('');
    this.OthersForm.get("optingDriverPhoneNo").setValue('');
  }
  getVehicleRegNo() {
    // var vendorid=this.OthersForm.get('vendorId').value;
    // this.OthersForm.get('vehicleRegId').setValue('');
    this.vehiclereglst = [];
    var unitid = this.authService.getUser().unitId;
    this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: any) => {
      if (response) {
        this.vehiclereglst = [];
        response.forEach(element => {
          if (element.unitID == unitid && element.isActive == true) {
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

