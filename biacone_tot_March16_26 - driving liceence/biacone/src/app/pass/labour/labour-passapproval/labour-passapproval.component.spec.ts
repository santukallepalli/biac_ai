import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { LabourPassapprovalComponent } from './labour-passapproval.component';

describe('LabourPassapprovalComponent', () => {
  let component: LabourPassapprovalComponent;
  let fixture: ComponentFixture<LabourPassapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ LabourPassapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LabourPassapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
