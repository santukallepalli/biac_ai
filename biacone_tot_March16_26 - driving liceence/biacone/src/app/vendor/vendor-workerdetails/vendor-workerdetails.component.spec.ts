import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorWorkerdetailsComponent } from './vendor-workerdetails.component';

describe('VendorWorkerdetailsComponent', () => {
  let component: VendorWorkerdetailsComponent;
  let fixture: ComponentFixture<VendorWorkerdetailsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorWorkerdetailsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorWorkerdetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
