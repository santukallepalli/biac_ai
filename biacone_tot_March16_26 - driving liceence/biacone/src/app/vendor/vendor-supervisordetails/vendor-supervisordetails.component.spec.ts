import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorSupervisordetailsComponent } from './vendor-supervisordetails.component';

describe('VendorSupervisordetailsComponent', () => {
  let component: VendorSupervisordetailsComponent;
  let fixture: ComponentFixture<VendorSupervisordetailsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorSupervisordetailsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorSupervisordetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
