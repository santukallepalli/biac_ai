import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SparevehicledetailsComponent } from './sparevehicledetails.component';

describe('SparevehicledetailsComponent', () => {
  let component: SparevehicledetailsComponent;
  let fixture: ComponentFixture<SparevehicledetailsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SparevehicledetailsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SparevehicledetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
