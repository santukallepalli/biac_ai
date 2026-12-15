import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { LabourPassrequestListComponent } from './labour-passrequest-list.component';

describe('LabourPassrequestListComponent', () => {
  let component: LabourPassrequestListComponent;
  let fixture: ComponentFixture<LabourPassrequestListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ LabourPassrequestListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LabourPassrequestListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
