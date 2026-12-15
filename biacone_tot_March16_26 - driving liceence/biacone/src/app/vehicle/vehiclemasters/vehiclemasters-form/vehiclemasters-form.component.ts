import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleMasterModel } from '../../models/vehiclemasters.model';
import { VehicleMastersService } from '../../services/vehiclemasters.services';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../../auth.service';

@Component({
  selector: 'app-vehiclemasters-form',
  templateUrl: './vehiclemasters-form.component.html',
  styleUrls: ['./vehiclemasters-form.component.css']
})
export class VehiclemastersFormComponent implements OnInit {

  masterForm: FormGroup;
  @Input() details: VehicleMasterModel;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedMasterId = 0;savebutton = false;
  currentDate = new Date(); status = true;
  constructor(private fb: FormBuilder, private authService: AuthService, private vehiclemasterServices: VehicleMastersService, private messageService: MessageService) { }

  ngOnInit() {
    this.createForm();
    this.masterForm.get('isRegistration').setValue('true');
    this.masterForm.get('isPollution').setValue('true');
    this.masterForm.get('isInsurance').setValue('true');
    this.masterForm.get('isFitness').setValue('true');
    this.masterForm.get('isPermit').setValue('true');
    this.masterForm.get('isRoadTax').setValue('true');
    this.vehiclemasterServices.VehicleMastersActionObservable.subscribe((masterId: number) => {
      if (masterId) {
        this.selectedMasterId = masterId;
        this.vehiclemasterServices.getVehicleMasters(masterId).subscribe((masterData: VehicleMasterModel) => {
          this.populateMasterDetais(masterData);
          console.log(masterData);
        });
      }
      this.requiredmsg = false;
    });

  }
  populateMasterDetais(masterVal: VehicleMasterModel) {
    this.masterForm.get('vehicleType').setValue(masterVal.vehicleType);
    this.masterForm.get('isRegistration').setValue(masterVal.isRegistration+"");
    this.masterForm.get('isPollution').setValue(masterVal.isPollution+"");
    this.masterForm.get('isInsurance').setValue(masterVal.isInsurance+"");
    this.masterForm.get('isFitness').setValue(masterVal.isFitness+"");
    this.masterForm.get('isPermit').setValue(masterVal.isPermit+"");
    this.masterForm.get('isRoadTax').setValue(masterVal.isRoadTax+"");
    this.status = masterVal.status;
  }
  createForm() {
    this.masterForm = this.fb.group({
      vehicleType: ['', Validators.required],
      isRegistration: ['', Validators.required],
      isPollution: ['', Validators.required],
      isInsurance: ['', Validators.required],
      isFitness: ['', Validators.required],
      isPermit: ['', Validators.required],
      isRoadTax: ['', Validators.required]
    });

    if (this.masterForm.valid) {
      this.disabled = true;
    }
  }
  registerMaster() {
    if (this.masterForm.valid) {
      this.requiredmsg = false;
      const MastersData = this.masterForm.value;
      MastersData.unitID = this.authService.getUser().unitId;
      MastersData.status = this.status;
      MastersData.vehicleTypeID = this.selectedMasterId;this.savebutton = true;
      this.vehiclemasterServices.addVehicleMasters(MastersData).subscribe((response: any) => {
        if (response) {
          if (this.selectedMasterId == 0) {
            this.messageService.add({ severity: 'success', summary: 'Vehicle Master added successfully', detail: '', sticky: false });
          }
          else {
            this.messageService.add({ severity: 'success', summary: 'Vehicle Master update successfully', detail: '', sticky: false });
          }
          this.vehiclemasterServices.notifyVehicleMastersCreated();
          this.formreset();
          this.selectedMasterId = 0;this.savebutton = false;
        }
      });
    }
    else {
      this.requiredmsg = true;
    }

  }
  formreset(){
    this.masterForm.reset();
    this.masterForm.get('isRegistration').setValue('true');
    this.masterForm.get('isPollution').setValue('true');
    this.masterForm.get('isInsurance').setValue('true');
    this.masterForm.get('isFitness').setValue('true');
    this.masterForm.get('isPermit').setValue('true');
    this.masterForm.get('isRoadTax').setValue('true');
  }

}
