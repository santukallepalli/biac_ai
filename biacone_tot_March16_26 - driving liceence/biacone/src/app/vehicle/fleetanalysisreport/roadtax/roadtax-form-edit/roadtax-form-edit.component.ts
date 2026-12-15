import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { RoadTax } from '../../../models/roadtax.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { RoadTaxService } from '../../../services/roadtax.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
@Component({
  selector: 'app-roadtax-form-edit',
  templateUrl: './roadtax-form-edit.component.html',
  styleUrls: ['./roadtax-form-edit.component.css']
})
export class RoadtaxFormEditComponent implements OnInit {

  roadtaxForm: FormGroup;
  @Input() details: RoadTax;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedroadtaxtId= 0;
  vendorbuslst:Array<Vendorbuses>;
  vehiclereglst=[];currentDate=new Date();
  firmReglst: FirmRegistrationModel[]=[];vendorId = 0;vehicleRegId=0;selectedDocument: File;documentUpload="";status=true;
  constructor(private router: Router, private route: ActivatedRoute,private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private roadTaxService: RoadTaxService,private messageService: MessageService,private firmegSerive: FirmRegistrationService,private authService: AuthService) {
   }
  ngOnInit() {
      this.createForm();
      const startDateIn = new Date();
      this.roadtaxForm.get('roadTaxValidity').setValue(startDateIn);
      this.roadtaxForm.get('isRoadTaxSubmitted').setValue('true');
      this.roadtaxForm.get('isRoadTaxValid').setValue('true');
      //this.getVindorbuses();
      //this.getvenodrFirmList();
      this.getVehicleRegNo();
      this.route.queryParams.subscribe(params => {
        this.vehicleRegId = params["firmregId"];
        this.roadTaxService.getRoadtaxByRegId(this.vehicleRegId).subscribe((roadtaxData: RoadTax) => {
          this.populateroadTaxtDetais(roadtaxData);
          console.log(roadtaxData);
      });
      });
    
    }
  createForm() {
      this.roadtaxForm = this.fb.group({
          //vendorId: ['', Validators.required],
          vehicleRegId: ['', Validators.required],
          roadTaxValidity: ['', Validators.required],
          isRoadTaxSubmitted: ['',Validators.required ],
          isRoadTaxValid: ['', Validators.required],
          description: ['', Validators.required],
      });

      if (this.roadtaxForm.valid) {
          this.disabled = true;
      }
  }
  onSelectedDocChange(event) {
    if (event.target.files.length > 0) {
      this.selectedDocument = event.target.files[0];
    }
  }
  populateroadTaxtDetais(getDetails: RoadTax) {
      //this.roadtaxForm.get("vendorId").setValue(getDetails.vendorId);
      this.vendorId=getDetails.vendorId;
    this.selectedroadtaxtId=getDetails.vehicleroadtaxId;
      this.roadtaxForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
      //const roadTaxValidity = new Date(getDetails.roadTaxValidity);
      this.roadtaxForm.get("roadTaxValidity").setValue(getDetails.roadTaxValidity);
      this.roadtaxForm.get("isRoadTaxSubmitted").setValue(getDetails.isRoadTaxSubmitted+"");
      this.roadtaxForm.get("isRoadTaxValid").setValue(getDetails.isRoadTaxValid+"");
      this.roadtaxForm.get("description").setValue(getDetails.description);
      this.documentUpload=getDetails.documentUpload;
      this.status=getDetails.isActive;
this.getVehicleRegNo();
  }
  registerRoadtax () {
      
      if (this.roadtaxForm.valid) {
          this.requiredmsg = false;
          const RoadtaxData = this.roadtaxForm.value;
          RoadtaxData.roadTaxValidity=this.formatDate(this.roadtaxForm.get("roadTaxValidity").value);
          RoadtaxData.vendorId=this.vendorId;
          RoadtaxData.unitID=this.authService.getUser().unitId;
          RoadtaxData.documentUpload=this.documentUpload;
              RoadtaxData.vehicleroadtaxId = this.selectedroadtaxtId;
              RoadtaxData.vehicleRegId=this.vehicleRegId;
              RoadtaxData.isActive=this.status;
              this.roadTaxService.addRoadtax(RoadtaxData).subscribe((response: any) => {
                if (response) {
                    const uploadImageData = new FormData();
                    uploadImageData.append('vehicleroadtaxId', response.vehicleroadtaxId);
                    if (this.selectedDocument != undefined || this.selectedDocument!=null) {
                        uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                        this.roadTaxService.uploadDocument(uploadImageData).subscribe((response: any) => {
                            this.messageService.add({ severity: 'success', summary: 'Road Tax update successfully', detail: '', sticky: false });
                            this.roadTaxService.notifyRoadtaxCreated();
                        });
                    }
                    else{ 
                    this.messageService.add({ severity: 'success', summary: 'Road Tax update successfully', detail: '', sticky: false });
                    this.roadTaxService.notifyRoadtaxCreated();
                    }
                   

                }
            });
          }
        }
  formreset() {
      this.roadtaxForm.reset();
      //this.roadtaxForm.get('vendorId').setValue('');
      this.roadtaxForm.get('vehicleRegId').setValue('');
      const startDateIn = new Date();
      this.roadtaxForm.get('roadTaxValidity').setValue(this.formatDate(startDateIn));
      this.roadtaxForm.get('isRoadTaxSubmitted').setValue('true');
      this.roadtaxForm.get('isRoadTaxValid').setValue('true');    
  }
  getVindorbuses() {
      this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
          if (response) { 
          this.vendorbuslst=response;
          console.log(this.vendorbuslst);
      }
      });
  }
  getVehicleRegNo(){
 // var vendorid=this.roadtaxForm.get('vendorId').value;
      //this.roadtaxForm.get('vehicleRegId').setValue('');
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
  getvenodrFirmList(){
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
