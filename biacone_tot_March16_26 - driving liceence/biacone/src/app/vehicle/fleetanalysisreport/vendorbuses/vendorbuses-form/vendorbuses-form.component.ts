import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-vendorbuses-form',
  templateUrl: './vendorbuses-form.component.html',
  styleUrls: ['./vendorbuses-form.component.css']
})
export class VendorbusesFormComponent implements OnInit {
    vendorbusesForm: FormGroup;
    @Input() disabled = false;
    selectedBusId: number;
    requiredmsg = false;
    constructor(private fb: FormBuilder, private vendorbusService: VendorbusesService,private messageService: MessageService) {
        this.createForm();
        this.selectedBusId = 0;

    }
    createForm() {
        this.vendorbusesForm = this.fb.group({
            vendorName: ['', Validators.required],
            description: ['', Validators.required],
           
        })
        if (this.vendorbusesForm.valid) {
            this.disabled = true;
        }
    }
    ngOnInit() {
        this.vendorbusService.vendorbusActionObservable.subscribe((busId: number) => {
            if (busId) {
                this.selectedBusId = busId;
                this.vendorbusService.getVendeorbuss(busId).subscribe((Getvendorbusdetails: Vendorbuses) => {
                    this.populateVendorbusDetais(Getvendorbusdetails);
                    console.log(Getvendorbusdetails);
                });
            }
            this.requiredmsg = false;
        });
    }

    populateVendorbusDetais(getvendorbus: Vendorbuses) {
        this.vendorbusesForm.get("vendorName").setValue(getvendorbus.vendorName);
        this.vendorbusesForm.get("description").setValue(getvendorbus.description);
    }
    VendorbusFormreset() {
        this.vendorbusesForm.reset();
    }
    registervendorBuses() {
        if (this.vendorbusesForm.valid) {
            this.requiredmsg = false;
            const vendorBusData = this.vendorbusesForm.value;
            if (this.selectedBusId == 0) {
                vendorBusData.vendorId = this.selectedBusId;
                vendorBusData.isActive = true;
                this.vendorbusService.addVendorbuss(vendorBusData).subscribe((response: any) => {
                    if (response) {
                        
                        this.messageService.add({ severity: 'success', summary: 'Venodr bus successfully', detail: '', sticky: false });
                        this.vendorbusService.notifyVendorbusCreated();
                        this.VendorbusFormreset();
                        this.selectedBusId = 0;

                    }
                });
            }
            else {
                vendorBusData.vendorId = this.selectedBusId;
                this.vendorbusService.addVendorbuss(vendorBusData).subscribe((response: any) => {
                    if (response) {
                        
                        this.messageService.add({ severity: 'success', summary: 'Vendor bus update successfully', detail: '', sticky: false });
                        this.vendorbusService.notifyVendorbusCreated();
                        this.VendorbusFormreset();
                        this.selectedBusId = 0;

                    }
                });
            }
        }
       
    }

}
