import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { PollutionCertificate } from '../../../models/pollutioncertificate.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { PollutioncertificateService } from '../../../services/pollutioncertificate.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../../auth.service';

@Component({
  selector: 'app-pollutioncertificate-form-edit',
  templateUrl: './pollutioncertificate-form-edit.component.html',
  styleUrls: ['./pollutioncertificate-form-edit.component.css']
})
export class PollutioncertificateFormEditComponent implements OnInit {

  PollutionForm: FormGroup;
  @Input() details: PollutionCertificate;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedPollId: number;
  vendorbuslst: Array<Vendorbuses>; vendorId = 0;selectedDocument: File;documentUpload="";status=true;
  vehiclereglst = []; currentDate = new Date(); firmReglst: FirmRegistrationModel[] = [];vehicleRegId=0;
  constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private pollutionService: PollutioncertificateService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
  }

  ngOnInit() {
    this.createForm();
    const startDateIn = new Date();
    this.PollutionForm.get('pollutionValidity').setValue(startDateIn);
    this.PollutionForm.get('isPollutionSubmitted').setValue('true');
    this.PollutionForm.get('isPollutionValid').setValue('true');
    this.selectedPollId = 0;
    //this.getVindorbuses();
    this.getVehicleRegNo();
    this.route.queryParams.subscribe(params => {
      this.vehicleRegId = params["firmregId"];
      this.pollutionService.getPollutioncertificatebyRegId(this.vehicleRegId).subscribe((polldetails: PollutionCertificate) => {
        this.populatePollutionDetais(polldetails);
        console.log(polldetails);
      });
    })

  }

  createForm() {
    this.PollutionForm = this.fb.group({
      // vendorId: ['', Validators.required],
      vehicleRegId: ['', Validators.required],
      pollutionValidity: ['', Validators.required],
      isPollutionSubmitted: ['', Validators.required],
      isPollutionValid: ['', Validators.required],
      description: ['', Validators.required],
    });

    if (this.PollutionForm.valid) {
      this.disabled = true;
    }

  }
  onSelectedDocChange(event) {
    if (event.target.files.length > 0) {
      this.selectedDocument = event.target.files[0];
    }
  }
  populatePollutionDetais(getDetails: PollutionCertificate) {
    this.vendorId=getDetails.vendorId;
    this.selectedPollId=getDetails.vehiclepollutionId;
    //this.PollutionForm.get("vendorId").setValue(getDetails.vendorId);
    this.PollutionForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
    //const pollutionValidity = new Date(getDetails.pollutionValidity);
    this.PollutionForm.get("pollutionValidity").setValue(getDetails.pollutionValidity);
    this.PollutionForm.get("isPollutionSubmitted").setValue(getDetails.isPollutionSubmitted + "");
    this.PollutionForm.get("isPollutionValid").setValue(getDetails.isPollutionValid + "");
    this.PollutionForm.get("description").setValue(getDetails.description);
    this.documentUpload=getDetails.documentUpload;
    this.status=getDetails.isActive;
    this.getVehicleRegNo();

  }
  registerPollution() {
    if (this.PollutionForm.valid) {
      this.requiredmsg = false;
      const PollutionData = this.PollutionForm.value;
      PollutionData.pollutionValidity = this.formatDate(this.PollutionForm.get("pollutionValidity").value);
      PollutionData.unitID = this.authService.getUser().unitId;
      PollutionData.vendorId = this.vendorId;
        PollutionData.vehiclepollutionId = this.selectedPollId;
        PollutionData.documentUpload=this.documentUpload;
        PollutionData.vehicleRegId=this.vehicleRegId;
        PollutionData.isActive=this.status;
        this.pollutionService.addPollutioncertificate(PollutionData).subscribe((response: any) => {
          if (response) {
            const uploadImageData = new FormData();
            uploadImageData.append('vehiclepollutionId', response.vehiclepollutionId);
            if (this.selectedDocument != undefined) {
                uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                this.pollutionService.uploadDocument(uploadImageData).subscribe((response: any) => {
                    this.pollutionService.notifyPollutioncertificateCreated();
                this.messageService.add({ severity: 'success', summary: 'Pollution Certificate update successfully', detail: '', sticky: false });
                });
            }
            else{
                this.pollutionService.notifyPollutioncertificateCreated();
                this.messageService.add({ severity: 'success', summary: 'Pollution Certificate update successfully', detail: '', sticky: false });
            }
          } 
        });
      }
    }
  formreset() {
    this.PollutionForm.reset();
    //this.PollutionForm.get('vendorId').setValue('');
    this.PollutionForm.get('vehicleRegId').setValue('');
    const startDateIn = new Date();
    this.PollutionForm.get('pollutionValidity').setValue(this.formatDate(startDateIn));
    this.PollutionForm.get('isPollutionSubmitted').setValue('true');
    this.PollutionForm.get('isPollutionValid').setValue('true');
  }
  getVindorbuses() {
    this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
      if (response) {
        this.vendorbuslst = response;
        //this.vendorbuslst = this.vendorbuslst.filter(status=>status.isActive==true);
        console.log(this.vendorbuslst);
      }
    });
  }
  getVehicleRegNo() {
    // var vendorid=this.PollutionForm.get('vendorId').value;
    // this.PollutionForm.get('vehicleRegId').setValue('');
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
