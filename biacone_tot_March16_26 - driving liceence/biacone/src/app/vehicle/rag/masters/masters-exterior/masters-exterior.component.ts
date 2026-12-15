import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-masters-exterior',
  templateUrl: './masters-exterior.component.html',
  styleUrls: ['./masters-exterior.component.css']
})
export class MastersExteriorComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  exteriorlst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}


  ngOnInit() {
    this.retrieveexteriorlst();
  }
  retrieveexteriorlst(){
    this.inspectionmasterServices.getallVehicleInspectionmaster().subscribe((response: any) => {
      if(response.length>6  ){
      this.exteriorlst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Saveexterior(){
    var count = 0;
    this.exteriorlst.forEach(exterior => {
      this.inspectionmasterServices.addVehicleInspectionmaster(exterior).subscribe((response: any) => {
        count++;
        if (this.exteriorlst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Vehicle Body","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":1});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Floor Board","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Tyres","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Wind Screen ( Scratches/Cracks)","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":'Doors/Windows/Beading',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Side mirrors","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.exteriorlst.push({"paramaterParentId":3,"maxMarks":0,"remarks":"","parameterParentName":"Grand Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    
  }
  formreset(){
    
  }
}
