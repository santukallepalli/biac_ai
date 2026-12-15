import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorTypeMasterModel } from '../../models/vendortypemaster.model';
import { vendortypemasterService } from '../../services/vendortypemaster.service';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../../auth.service';


@Component({
  selector: 'app-typemaster-form',
  templateUrl: './typemaster-form.component.html',
  styleUrls: ['./typemaster-form.component.css']
})
export class TypemasterFormComponent implements OnInit {

  masterForm: FormGroup;
  @Input() details: VendorTypeMasterModel;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedMasterId = 0;savebutton = false;
  currentDate = new Date(); status = 'Active';
  constructor(private fb: FormBuilder, private authService: AuthService, private vehiclemasterServices: vendortypemasterService, private messageService: MessageService) { }

  ngOnInit() {
    this.createForm();
    this.vehiclemasterServices.vendortypemasterActionObservable.subscribe((masterId: number) => {
      if (masterId) {
        this.selectedMasterId = masterId;
        this.vehiclemasterServices.getVendorTypeMaster(masterId).subscribe((masterData: VendorTypeMasterModel) => {
          this.populateMasterDetais(masterData);
          console.log(masterData);
        });
      }
      this.requiredmsg = false;
    });

  }
  populateMasterDetais(masterVal: VendorTypeMasterModel) {
    this.masterForm.get('vendorType').setValue(masterVal.vendorType);
    this.masterForm.get('description').setValue(masterVal.description+"");
    this.status = masterVal.status;
  }
  createForm() {
    this.masterForm = this.fb.group({
      vendorType: ['', Validators.required],
      description: ['', Validators.required]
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
      MastersData.vendorTypeMasterId = this.selectedMasterId;this.savebutton = true;
      this.vehiclemasterServices.addvendortypemaster(MastersData).subscribe((response: any) => {
        if (response) {
          if (this.selectedMasterId == 0) {
            this.messageService.add({ severity: 'success', summary: 'Vendor Type Master added successfully', detail: '', sticky: false });
          }
          else {
            this.messageService.add({ severity: 'success', summary: 'Vendor Type Master successfully', detail: '', sticky: false });
          }
          this.vehiclemasterServices.notifyvendortypemasterCreated();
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
  }

}
