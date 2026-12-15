import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services';
import { RagVehicleInspectionmaster } from '../../../models/ragvehicleinspectionmaster.model';
import { RagVehicleInspectionParameterServices } from '../../../services/ragvehicleinspectionparameter.service';
import { RagVehicleInspectionParameter } from '../../../models/ragvehicleinspectionparameter.model';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model';
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-inspectionparamaters-form',
  templateUrl: './inspectionparamaters-form.component.html',
  styleUrls: ['./inspectionparamaters-form.component.css']
})
export class InspectionparamatersFormComponent implements OnInit {

  parameterForm: FormGroup;
  @Input() disabled = false;
  selectedParameterId: number;
  requiredmsg = false;
  headerlst: Array<RagVehicleParameters>;status=true;
  constructor(private fb: FormBuilder, private parameterService: RagVehicleparametersServices, private inspectionparameterService: RagVehicleInspectionParameterServices,private messageService: MessageService) {
    this.createForm();
    this.selectedParameterId = 0;
    this.getParametersHeader();

  }
  createForm() {
    this.parameterForm = this.fb.group({
      inspectionParameterName: ['', Validators.required],
      paramaterParentId: ['', Validators.required],
      description: ['', Validators.required],

    })
    if (this.parameterForm.valid) {
      this.disabled = true;
    }
  }
  ngOnInit() {
    this.inspectionparameterService.vehicleinspectionparameterActionObservable.subscribe((parmeterId: number) => {
      if (parmeterId) {
        this.selectedParameterId = parmeterId;
        this.inspectionparameterService.getvehicleinspectionparameter(parmeterId).subscribe((Getparameterdetails: RagVehicleInspectionParameter) => {
          this.populateDetais(Getparameterdetails);
          console.log(Getparameterdetails);
        });
      }
      this.requiredmsg = false;
    });
  }
  getParametersHeader() {
    this.parameterService.getallVehicleparameters().subscribe((response: any) => {
      if (response) {
        this.headerlst=response;
      }
    });
  }

  populateDetais(getparameter: RagVehicleInspectionParameter) {
    this.parameterForm.get("inspectionParameterName").setValue(getparameter.inspectionParameterName);
    this.parameterForm.get("paramaterParentId").setValue(getparameter.paramaterParentId);
    this.parameterForm.get("description").setValue(getparameter.description);
    this.status=getparameter.isActive;
  }
  parameterFormreset() {
    this.parameterForm.reset();
    this.parameterForm.get('paramaterParentId').setValue('');
    
  }
  Addrparameter() {
    if (this.parameterForm.valid) {
      this.requiredmsg = false;
      const ParameterData = this.parameterForm.value;
      if (this.selectedParameterId == 0) {
        ParameterData.inspectionParameterId = this.selectedParameterId;
        ParameterData.isActive = true;
        this.inspectionparameterService.addvehicleinspectionparameter(ParameterData).subscribe((response: any) => {
          if (response) {
            
            this.messageService.add({ severity: 'success', summary: 'Parameter added successfully', detail: '', sticky: false });
            this.inspectionparameterService.notifyvehicleinspectionparameterCreated();
            this.parameterFormreset();
            this.selectedParameterId = 0;

          }
        });
      }
      else {
        ParameterData.inspectionParameterId = this.selectedParameterId;
        ParameterData.isActive=this.status;
        this.inspectionparameterService.addvehicleinspectionparameter(ParameterData).subscribe((response: any) => {
          if (response) {
            
            this.messageService.add({ severity: 'success', summary: 'Parameter update successfully', detail: '', sticky: false });
            this.inspectionparameterService.notifyvehicleinspectionparameterCreated();
            this.parameterFormreset();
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