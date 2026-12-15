import { Component, OnInit, ViewChild } from '@angular/core';
import { AuthService } from './../../../../auth.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { LabourPassRequestServices } from './../../../services/labour-passrequest.services';
import { LabourPassRequestModel, Labourpasslistmodel } from '../../../models/labour-passrequest.model';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-labour-passrequest-list',
  templateUrl: './labour-passrequest-list.component.html',
  styleUrls: ['./labour-passrequest-list.component.css']
})
export class LabourPassrequestListComponent implements OnInit {
  labourrqestlst: LabourPassRequestModel[] = []; vehicleRegId = 0;
  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ""; status = "All";remarks="";
  closeResult: string;
  constructor(private orgService: OrganizationService, private labourpassService: LabourPassRequestServices,private modalService: NgbModal,private messageService: MessageService,private router: Router, private route: ActivatedRoute) {

  }

  ngOnInit() {
    this.retrivelabourrqestlst();
    this.getOrganizationUnitlist();
    this.labourpassService.labourPassRequestCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrivelabourrqestlst();
      }
    });
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        'print',
        {
          extend: 'pdf',
          title: 'Road Tax',
          filename: 'Roadtax',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }

        }, {
          extend: 'excel',
          title: 'Road Tax',
          filename: 'Roadtax',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }
        }]


    };
  }
  retrivelabourrqestlst() {
    this.labourpassService.getalllabourPassRequest().subscribe((response: any) => {
      this.labourrqestlst = response;
      this.rerender();

    });
  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    this.dtTrigger.unsubscribe();
  }
  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }
  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
    });
  }
  editlabour(labourPassId: number) {
    this.labourpassService.editlabourPassRequestRequest(labourPassId);
  }
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  
  changeStatusFilter(event) {
    this.status = event.currentTarget.value;
    this.performUnit();
  }
  performUnit(){
    if(this.unitId!=""){
      if (this.status == "All") {
        this.labourpassService.getByrequestUnitId(Number(this.unitId)).subscribe((response: any) => {
          this.labourrqestlst = response;
          this.rerender();
  
        });
      }
      else if (this.status == "Pending") {
        this.labourpassService.getByrequestUnitIdAndSubmission(Number(this.unitId),this.status).subscribe((response: any) => {
          this.labourrqestlst = response;
          this.rerender();
  
        });
      }
      else if (this.status == "Approve" || this.status == "Reject") {
        this.labourpassService.getByrequestUnitIdAndStatus(Number(this.unitId),this.status).subscribe((response: any) => {
          
          this.labourrqestlst = response;
          this.rerender();
  
        });
      }
    }
    else{
      if (this.status == "All") {
        this.retrivelabourrqestlst();
      }
      else if (this.status == "Pending") {
        this.labourpassService.getBySubmission(this.status).subscribe((response: any) => {
          this.labourrqestlst = response;
          this.rerender();
  
        });
      }
      else if (this.status == "Approve" || this.status == "Reject") {
        this.labourpassService.getAllDetailsByStatus(this.status).subscribe((response: any) => {
          
          this.labourrqestlst = response;
          this.rerender();
  
        });
      }
    }
  }
  GotoApproval(labourPassId: number){

  }
  GotoSecurityClearence(labourPassId: number){

  }
  showRemarks(content,labourdata:LabourPassRequestModel){
    this.remarks=labourdata.rejectedRemarks;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;
  
    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  }
  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }
    
  }
}
