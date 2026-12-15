import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-masters-document',
  templateUrl: './masters-document.component.html',
  styleUrls: ['./masters-document.component.css']
})
export class MastersDocumentComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  documentlst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}

  ngOnInit() {
    this.retrievedocumentlst();
  }
  retrievedocumentlst(){
    this.inspectionmasterServices.getallDetailsbyPramaterId(7).subscribe((response: any) => {
      if(response.length>0  ){
      this.documentlst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Savedocument(){
    var count = 0;
    this.documentlst.forEach(document => {
      this.inspectionmasterServices.addVehicleInspectionmaster(document).subscribe((response: any) => {
        count++;
        if (this.documentlst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0, "remarks":"","parameterParentName":"Registration Papers","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":1});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Insurance","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Road Tax","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Pollution","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":'Vehicle Permit',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Vehicle Fitness","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Drivers License","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Driver Medical	","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":8});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Esi & Pf","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":9});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Slaray & Bonus","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":10});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"First Aid Box","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":11});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Fire Extinguisher","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":12});
    // this.documentlst.push({"paramaterParentId":7,"maxMarks":0,"remarks":"","parameterParentName":"Grand Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":13});
    
  }
  formreset(){
    
  }

}
