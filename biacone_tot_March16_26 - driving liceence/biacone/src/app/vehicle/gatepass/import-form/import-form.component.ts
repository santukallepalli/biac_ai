import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { Vehicle_GatePass } from '../../models/vehicle_gatepass.model';
import { GatepassService } from '../../services/gatepass.service';
import { Organization } from '../../../admin/models/organization.model';
import { OrganizationService } from '../../../admin/organization.service';
import { MessageService } from 'primeng/api';
@Component({
    selector: 'app-import-form',
    templateUrl: './import-form.component.html',
    styleUrls: ['./import-form.component.css']
})
export class ImportFormComponent implements OnInit, OnChanges {
    importForm: FormGroup;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedvehicleId: number;
    units: Array<Organization> = [];
    minimumDate = new Date();
    
    constructor(private fb: FormBuilder, private VehiclegatepassService: GatepassService, private orgService: OrganizationService,private messageService: MessageService) {
        this.selectedvehicleId = 0;
        this.createForm();
        var newDate=new Date();
        this.importForm.get("checkInTime").setValue(newDate.getHours()+":"+newDate.getMinutes()+":"+newDate.getSeconds());
        this.importForm.get("checkOutTime").setValue(newDate.getHours()+":"+newDate.getMinutes()+":"+newDate.getSeconds());

    }
    createForm() {
        this.importForm = this.fb.group({
            driverName: ['', Validators.required],
            cleanerName: ['', Validators.required],
            driverMobile: ['', [Validators.required, Validators.pattern(/^(?!(\d)\1+$)(?:\(?\+\d{1,3}\)?[- ]?|0)?\d{10}$/)]],
            vehicleNumber: ['', Validators.required],
            unit: ['', Validators.required],
            typeOfVehicle: ['', Validators.required],
            containerNo: ['', Validators.required],
            aadharNo: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(12)]],
            purposeOfVisit: ['', Validators.required],
            gender: [''],
            fromDate: [''],
            toDate: [''],
            checkInTime: [''],
            checkOutTime: [''],
            multipleDays: [''],
            multipleTimes: [''],

        });

        if (this.importForm.valid) {
            this.disabled = true;
        }

    }
    mappingFormData() {

    }
    ngOnInit() {
        this.getUnits();
        this.importForm.get('gender').setValue('male');
        const startDateIn = new Date();
        // console.log(startDateIn.toLocaleTimeString());
        const CheckTimeIn = this.convertTime(startDateIn.toLocaleTimeString());
        this.importForm.get('fromDate').setValue(startDateIn);
        this.importForm.get('toDate').setValue(startDateIn);

        this.VehiclegatepassService.gatepassActionObservable.subscribe((getePassId: number) => {
            if (getePassId) {
                this.selectedvehicleId = getePassId;
                this.VehiclegatepassService.getGatepassRequest(getePassId).subscribe((Gatepassdetails: Vehicle_GatePass) => {
                    this.populateGatepassDetais(Gatepassdetails);
                    console.log(Gatepassdetails);
                });
            }
        });
    }
    ngOnChanges() {
      
    }
    populateGatepassDetais(gatePassdetails: Vehicle_GatePass) {

        this.importForm.get("driverName").setValue(gatePassdetails.driverName);
        this.importForm.get("cleanerName").setValue(gatePassdetails.cleanerName);
        this.importForm.get("driverMobile").setValue(gatePassdetails.driverMobile);
        this.importForm.get("vehicleNumber").setValue(gatePassdetails.vehicleNumber);
        this.importForm.get("unit").setValue(gatePassdetails.unit);
        this.importForm.get("typeOfVehicle").setValue(gatePassdetails.typeOfVehicle);
        this.importForm.get("containerNo").setValue(gatePassdetails.containerNo);
        this.importForm.get("aadharNo").setValue(gatePassdetails.aadharNo);
        this.importForm.get("purposeOfVisit").setValue(gatePassdetails.purposeOfVisit);
        this.importForm.get("gender").setValue(gatePassdetails.gender);
        //const fromDate = new Date(gatePassdetails.fromDate);
        this.importForm.get("fromDate").setValue(gatePassdetails.fromDate);
        //const toDate = new Date(gatePassdetails.toDate);
        this.importForm.get("toDate").setValue(gatePassdetails.toDate);
        this.importForm.get("checkInTime").setValue(gatePassdetails.checkInTime);
        this.importForm.get("checkOutTime").setValue(gatePassdetails.checkOutTime);
       // this.importForm.get("checkOutTime").setValue(this.convertTime(null));
        this.importForm.get("multipleDays").setValue(gatePassdetails.multipleDays);
        this.importForm.get("multipleTimes").setValue(gatePassdetails.multipleTimes);


    }
    GatepassFormreset() {
        this.importForm.reset();
        this.importForm.get('gender').setValue('male');
        const startDateIn = new Date();
        const CheckTimeIn = this.convertTime(startDateIn.toLocaleTimeString());
        this.importForm.get('fromDate').setValue(this.formatDate(startDateIn));
        this.importForm.get('toDate').setValue(this.formatDate(startDateIn));
        this.importForm.controls['unit'].setValue('', { onlySelf: true });
        this.importForm.get("checkInTime").setValue(startDateIn.getHours()+":"+startDateIn.getMinutes()+":"+startDateIn.getSeconds());
        this.importForm.get("checkOutTime").setValue(startDateIn.getHours()+":"+startDateIn.getMinutes()+":"+startDateIn.getSeconds());
    }
    registerGatePass() {    
       
        if (this.importForm.valid) {
            this.requiredmsg = false;
            const GatePassData = this.importForm.value;
            GatePassData.fromDate=this.formatDate(this.importForm.get("fromDate").value);
            GatePassData.toDate=this.formatDate(this.importForm.get("toDate").value);
           GatePassData.checkInTime=this.AddTimeInDate(this.importForm.get("checkInTime").value);
           GatePassData.checkOutTime=this.AddTimeInDate(this.importForm.get("checkOutTime").value);
           // alert(this.importForm.get("checkInTime").value);
           // alert(GatePassData.fromDate);
            if (this.selectedvehicleId == 0) {
                GatePassData.vehicleGatePassId = this.selectedvehicleId;
                this.VehiclegatepassService.addGatepassRequest(GatePassData).subscribe((response: any) => {
                    if (response) {
                        
                        this.messageService.add({ severity: 'success', summary: 'Gate Pass added successfully', detail: '', sticky: false });
                        this.VehiclegatepassService.notifyGatepassCreated();
                        this.GatepassFormreset();
                        this.selectedvehicleId = 0;

                    }
                });
            }
            else {
                GatePassData.vehicleGatePassId = this.selectedvehicleId;
                this.VehiclegatepassService.addGatepassRequest(GatePassData).subscribe((response: any) => {
                    if (response) {
                        
                        this.messageService.add({ severity: 'success', summary: 'Gate Pass update successfully', detail: '', sticky: false });
                        this.VehiclegatepassService.notifyGatepassCreated();
                        this.GatepassFormreset();
                        this.selectedvehicleId = 0;

                    }
                });
            }
        }
        else {
            this.requiredmsg = true;
        }
    }
    getUnits() {
        this.orgService.getOrganizationUnits().subscribe((response: [any]) => {
            this.units = response;
        });
    }

    convertTime(timeStr: string) {  

        const dt = new Date();
        if (timeStr) {
            const timeSlices = timeStr.split(':');
            // console.log("this hour " + timeSlices[0]);
            // console.log("this Minit " + timeSlices[1]);
            // console.log("this sec " + timeSlices[2]);
            const hours = timeSlices[0];
            const mins = timeSlices[1];
            const secs = timeSlices[2];

            dt.setHours(Number(hours));
            dt.setMinutes(Number(mins));
            dt.setSeconds(Number(secs));

        }

        return dt;
    }
    numberOnly(event): boolean {
        const charCode = (event.which) ? event.which : event.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;

    }
    AddTimeInDate(timevalue:string){
var splittime=timevalue.split(":");
var newDate=new Date();
 newDate.setHours(parseInt(splittime[0]));
 newDate.setMinutes(parseInt(splittime[1]));
 newDate.setSeconds(parseInt(splittime[2]));
 return newDate;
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
