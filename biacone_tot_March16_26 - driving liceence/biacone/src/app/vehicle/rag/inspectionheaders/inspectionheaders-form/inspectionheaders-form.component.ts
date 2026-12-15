import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model';
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-inspectionheaders-form',
  templateUrl: './inspectionheaders-form.component.html',
  styleUrls: ['./inspectionheaders-form.component.css']
})
export class InspectionheadersFormComponent implements OnInit {

  headerForm: FormGroup;
  @Input() disabled = false;
  selectedParameterId: number;
  requiredmsg = false;status=true;
  constructor(private fb: FormBuilder, private parameterService: RagVehicleparametersServices,private messageService: MessageService) {
      this.createForm();
      this.selectedParameterId = 0;

  }
  createForm() {
      this.headerForm = this.fb.group({
        parameterParentName: ['', Validators.required],
         description: ['', Validators.required],
         
      })
      if (this.headerForm.valid) {
          this.disabled = true;
      }
  }
  ngOnInit() {
      this.parameterService.VehicleparametersActionObservable.subscribe((parmeterId: number) => {
          if (parmeterId) {
              this.selectedParameterId = parmeterId;
              this.parameterService.getVehicleparameter(parmeterId).subscribe((Getparameterdetails: RagVehicleParameters) => {
                  this.populateVendorbusDetais(Getparameterdetails);
                  console.log(Getparameterdetails);
              });
          }
          this.requiredmsg = false;
      });
  }

  populateVendorbusDetais(getparameter: RagVehicleParameters) {
      this.headerForm.get("parameterParentName").setValue(getparameter.parameterParentName);
      this.headerForm.get("description").setValue(getparameter.description);
      this.status=getparameter.isActive;
  }
  HeaderFormreset() {
      this.headerForm.reset();
  }
  AddParameterheader() {
      if (this.headerForm.valid) {
          this.requiredmsg = false;
          const ParameterData = this.headerForm.value;
          if (this.selectedParameterId == 0) {
            ParameterData.paramaterParentId = this.selectedParameterId;
            ParameterData.isActive = true;
              this.parameterService.addVehicleparameters(ParameterData).subscribe((response: any) => {
                  if (response) {
                      
                      this.messageService.add({ severity: 'success', summary: 'Inspection Parameter added successfully', detail: '', sticky: false });
                      this.parameterService.notifyVehicleparametersCreated();
                      this.HeaderFormreset();
                      this.selectedParameterId = 0;

                  }
              });
          }
          else {
            ParameterData.paramaterParentId = this.selectedParameterId;
            ParameterData.isActive=this.status;
              this.parameterService.addVehicleparameters(ParameterData).subscribe((response: any) => {
                  if (response) {
                      
                      this.messageService.add({ severity: 'success', summary: 'Inspection Parameter update successfully', detail: '', sticky: false });
                      this.parameterService.notifyVehicleparametersCreated();
                      this.HeaderFormreset();
                      this.selectedParameterId = 0;

                  }
              });
          }
      }
      else {
          this.requiredmsg = true;
      }
  }

}
