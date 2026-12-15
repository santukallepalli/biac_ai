import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorDriverdetailsComponent } from './vendor-driverdetails.component';

describe('VendorDriverdetailsComponent', () => {
  let component: VendorDriverdetailsComponent;
  let fixture: ComponentFixture<VendorDriverdetailsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorDriverdetailsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorDriverdetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
