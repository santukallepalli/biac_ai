import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-masters-spares',
  templateUrl: './masters-spares.component.html',
  styleUrls: ['./masters-spares.component.css']
})
export class MastersSparesComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  spareslst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}


  ngOnInit() {
    this.retrievespareslst();
  }
  retrievespareslst(){
    this.inspectionmasterServices.getallDetailsbyPramaterId(4).subscribe((response: any) => {
      if(response.length>0 ){
      this.spareslst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Savespares(){
    var count = 0;
    this.spareslst.forEach(spares => {
      this.inspectionmasterServices.addVehicleInspectionmaster(spares).subscribe((response: any) => {
        count++;
        if (this.spareslst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Cleanliness","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true ,"sno":1});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Spare wheel","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Jack & Wheel Braze","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Air Fresheners","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":'Radio/Cassette/CD/DVD Player',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Fire Extinguisher","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"first aid box","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    // this.spareslst.push({"paramaterParentId":4,"maxMarks":0,"remarks":"","parameterParentName":"Grand Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":8});
    
  }
  formreset(){
    
  }
}
